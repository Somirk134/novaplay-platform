package com.novaplay.module.governance.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.application.assembler.ReviewAssembler;
import com.novaplay.module.governance.application.command.*;
import com.novaplay.module.governance.domain.enums.*;
import com.novaplay.module.governance.domain.event.*;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.domain.repository.*;
import com.novaplay.module.governance.domain.service.ReviewDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewApplicationService {

    private final ReviewRepository reviewRepository;
    private final ReviewDimensionRepository dimensionRepository;
    private final ReviewTagRepository tagRepository;
    private final ReviewMediaRepository mediaRepository;
    private final ReviewAppendRepository appendRepository;
    private final ReviewReplyRepository replyRepository;
    private final ReviewLikeRepository likeRepository;
    private final ReviewReportRepository reportRepository;
    private final ReviewDomainService reviewDomainService;
    private final ReviewCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateReviewCommand cmd) {
        OrderGateway.OrderSnapshot order = reviewDomainService.assertCanCreate(cmd.getOrderId(), cmd.getUserId());
        LocalDateTime now = LocalDateTime.now(clock);
        List<ReviewDimension> dimensions = ReviewAssembler.toDimensions(cmd.getDimensions());
        List<ReviewTag> tags = ReviewAssembler.toTags(cmd.getTags());
        List<ReviewMedia> media = ReviewAssembler.toMedia(cmd.getMedia());
        boolean anonymous = cmd.getIsAnonymous() != null && cmd.getIsAnonymous();
        Review review = Review.create(cmd.getOrderId(), cmd.getUserId(), order.companionId(),
                order.studioId(), cmd.getOverallScore(), cmd.getContent(), anonymous,
                dimensions, tags, media, now);
        review = reviewRepository.save(review);
        Long reviewId = review.getId();
        dimensionRepository.saveBatch(reviewId, review.getDimensions());
        tagRepository.saveBatch(reviewId, review.getTags());
        mediaRepository.saveBatch(reviewId, review.getMedia());
        evictAll(review);
        eventPublisher.publish(new ReviewCreatedEvent(reviewId, cmd.getOrderId(), cmd.getUserId(),
                order.companionId(), ReviewStatus.PENDING.name()));
        return reviewId;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long append(AppendReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        reviewDomainService.assertCanAppend(review, cmd.getUserId());
        LocalDateTime now = LocalDateTime.now(clock);
        review.append(cmd.getContent(), now);
        ReviewAppend saved = appendRepository.save(ReviewAppend.builder()
                .reviewId(review.getId()).content(cmd.getContent()).appendAt(now).build());
        reviewRepository.update(review);
        evictAll(review);
        eventPublisher.publish(new ReviewUpdatedEvent(review.getId(), "APPEND"));
        return saved.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public Long reply(ReplyReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        if (replyRepository.findByReviewId(cmd.getReviewId()).isPresent()) {
            throw new BusinessException(ReviewErrorCode.DUPLICATE_REPLY);
        }
        ReplyType replyType = ReplyType.valueOf(cmd.getReplyType());
        Long companionId = replyType == ReplyType.COMPANION ? review.getCompanionId() : null;
        ReviewReply reply = ReviewReply.create(cmd.getReviewId(), companionId, cmd.getReplierId(),
                replyType, cmd.getContent());
        reply = replyRepository.save(reply);
        cacheGateway.evictReply(cmd.getReviewId());
        cacheGateway.evictDetail(cmd.getReviewId());
        eventPublisher.publish(new ReviewRepliedEvent(cmd.getReviewId(), reply.getId(),
                replyType.name(), cmd.getReplierId()));
        return reply.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void like(LikeReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        if (likeRepository.exists(cmd.getReviewId(), cmd.getUserId())) {
            throw new BusinessException(ReviewErrorCode.DUPLICATE_LIKE);
        }
        ReviewLike like = ReviewLike.builder()
                .reviewId(cmd.getReviewId()).userId(cmd.getUserId()).liked(true).build();
        likeRepository.save(like);
        review.incrementLike();
        reviewRepository.update(review);
        cacheGateway.evictLike(cmd.getReviewId(), cmd.getUserId());
        cacheGateway.evictDetail(cmd.getReviewId());
        eventPublisher.publish(new ReviewLikedEvent(cmd.getReviewId(), cmd.getUserId(), true, review.getLikeCount()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlike(UnlikeReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        ReviewLike like = likeRepository.findByReviewIdAndUserId(cmd.getReviewId(), cmd.getUserId())
                .orElseThrow(() -> new BusinessException(ReviewErrorCode.LIKE_NOT_FOUND));
        likeRepository.delete(like.getId());
        review.decrementLike();
        reviewRepository.update(review);
        cacheGateway.evictLike(cmd.getReviewId(), cmd.getUserId());
        cacheGateway.evictDetail(cmd.getReviewId());
        eventPublisher.publish(new ReviewLikedEvent(cmd.getReviewId(), cmd.getUserId(), false, review.getLikeCount()));
    }

    @Transactional(rollbackFor = Exception.class)
    public Long report(ReportReviewCommand cmd) {
        requireReview(cmd.getReviewId());
        if (reportRepository.findByReviewAndReporter(cmd.getReviewId(), cmd.getReporterId()).isPresent()) {
            throw new BusinessException(ReviewErrorCode.DUPLICATE_REPORT);
        }
        ReportType reportType = ReportType.valueOf(cmd.getReportType());
        ReviewReport report = ReviewReport.create(cmd.getReporterId(), cmd.getReviewId(),
                reportType, cmd.getEvidenceOssFileIds());
        report = reportRepository.save(report);
        cacheGateway.evictReportPending(cmd.getReviewId());
        eventPublisher.publish(new ReviewReportedEvent(cmd.getReviewId(), report.getId(),
                cmd.getReporterId(), reportType.name()));
        return report.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void approve(ApproveReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        LocalDateTime now = LocalDateTime.now(clock);
        review.approve(now);
        reviewRepository.update(review);
        evictAll(review);
        eventPublisher.publish(new ReviewApprovedEvent(review.getId(), review.getCompanionId(), review.getOverallScore()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void reject(RejectReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        review.reject(cmd.getReason());
        reviewRepository.update(review);
        evictAll(review);
        eventPublisher.publish(new ReviewRejectedEvent(review.getId(), cmd.getReason()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void hide(HideReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        LocalDateTime now = LocalDateTime.now(clock);
        review.hide(cmd.getOperatorId(), cmd.getReason(), now);
        reviewRepository.update(review);
        evictAll(review);
        eventPublisher.publish(new ReviewDeletedEvent(review.getId(), cmd.getReason(), cmd.getOperatorId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void restore(RestoreReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        review.restore();
        reviewRepository.update(review);
        evictAll(review);
        eventPublisher.publish(new ReviewApprovedEvent(review.getId(), review.getCompanionId(), review.getOverallScore()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(DeleteReviewCommand cmd) {
        Review review = requireReview(cmd.getReviewId());
        review.delete();
        reviewRepository.update(review);
        evictAll(review);
        eventPublisher.publish(new ReviewDeletedEvent(review.getId(), cmd.getReason(), cmd.getOperatorId()));
    }

    private Review requireReview(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException(ReviewErrorCode.REVIEW_NOT_FOUND));
    }

    private void evictAll(Review review) {
        cacheGateway.evictDetail(review.getId());
        cacheGateway.evictList(review.getCompanionId(), review.getStudioId(), review.getUserId());
        cacheGateway.evictStatistics("COMPANION", review.getCompanionId());
        if (review.getStudioId() != null) {
            cacheGateway.evictStatistics("STUDIO", review.getStudioId());
        }
    }
}
