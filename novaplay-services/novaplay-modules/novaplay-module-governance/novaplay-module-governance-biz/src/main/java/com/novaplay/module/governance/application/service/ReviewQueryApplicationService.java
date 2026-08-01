package com.novaplay.module.governance.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.governance.api.dto.ReviewableDTO;
import com.novaplay.module.governance.api.dto.ReviewDetailDTO;
import com.novaplay.module.governance.api.dto.ReviewListItemDTO;
import com.novaplay.module.governance.application.assembler.ReviewAssembler;
import com.novaplay.module.governance.application.query.*;
import com.novaplay.module.governance.application.support.ReviewCacheKeys;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import com.novaplay.module.governance.domain.enums.ReviewStatus;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.model.ReviewAppend;
import com.novaplay.module.governance.domain.model.ReviewReply;
import com.novaplay.module.governance.domain.model.ReviewStatistics;
import com.novaplay.module.governance.domain.repository.*;
import com.novaplay.module.governance.domain.service.ReviewDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewQueryApplicationService {

    private final ReviewRepository reviewRepository;
    private final ReviewAppendRepository appendRepository;
    private final ReviewReplyRepository replyRepository;
    private final ReviewDimensionRepository dimensionRepository;
    private final ReviewTagRepository tagRepository;
    private final ReviewMediaRepository mediaRepository;
    private final ReviewCacheGateway cacheGateway;
    private final OrderGateway orderGateway;
    private final ReviewDomainService reviewDomainService;
    private final CacheService cacheService;
    private final Clock clock;

    public ReviewDetailDTO getById(QueryReviewQuery query) {
        String cacheKey = ReviewCacheKeys.detail(query.getReviewId());
        Optional<ReviewDetailDTO> cached = cacheService.get(cacheKey, ReviewDetailDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Review review = loadFullReview(query.getReviewId());
        ReviewAppend append = appendRepository.findByReviewId(query.getReviewId()).orElse(null);
        ReviewReply reply = replyRepository.findByReviewId(query.getReviewId()).orElse(null);
        ReviewDetailDTO dto = ReviewAssembler.toDetailDTO(review, append, reply);
        cacheService.set(cacheKey, dto, ReviewCacheKeys.DETAIL_TTL);
        return dto;
    }

    public PageResult<ReviewListItemDTO> listByCompanion(CompanionReviewListQuery query) {
        ReviewSearchCriteria criteria = ReviewSearchCriteria.builder()
                .companionId(query.getCompanionId())
                .status(ReviewStatus.APPROVED)
                .sort(query.getSort())
                .build();
        int page = Math.max(query.getPage(), 0);
        int size = query.getSize() <= 0 ? 20 : query.getSize();
        long total = reviewRepository.count(criteria);
        List<ReviewListItemDTO> items = reviewRepository.search(criteria, page * size, size)
                .stream().map(r -> ReviewAssembler.toListItemDTO(r,
                        replyRepository.findByReviewId(r.getId()).isPresent()))
                .toList();
        return PageResult.of(items, total, page, size);
    }

    public PageResult<ReviewListItemDTO> listByStudio(StudioReviewListQuery query) {
        ReviewSearchCriteria criteria = ReviewSearchCriteria.builder()
                .studioId(query.getStudioId())
                .status(ReviewStatus.APPROVED)
                .sort(query.getSort())
                .build();
        int page = Math.max(query.getPage(), 0);
        int size = query.getSize() <= 0 ? 20 : query.getSize();
        long total = reviewRepository.count(criteria);
        List<ReviewListItemDTO> items = reviewRepository.search(criteria, page * size, size)
                .stream().map(r -> ReviewAssembler.toListItemDTO(r,
                        replyRepository.findByReviewId(r.getId()).isPresent()))
                .toList();
        return PageResult.of(items, total, page, size);
    }

    public PageResult<ReviewListItemDTO> listByUser(ReviewListQuery query) {
        ReviewSearchCriteria criteria = ReviewSearchCriteria.builder()
                .userId(query.getUserId())
                .build();
        int page = Math.max(query.getPage(), 0);
        int size = query.getSize() <= 0 ? 20 : query.getSize();
        long total = reviewRepository.count(criteria);
        List<ReviewListItemDTO> items = reviewRepository.search(criteria, page * size, size)
                .stream().map(r -> ReviewAssembler.toListItemDTO(r,
                        replyRepository.findByReviewId(r.getId()).isPresent()))
                .toList();
        return PageResult.of(items, total, page, size);
    }

    public Optional<ReviewDetailDTO> getByOrder(OrderReviewQuery query) {
        return reviewRepository.findByOrderId(query.getOrderId()).map(review -> {
            ReviewAppend append = appendRepository.findByReviewId(review.getId()).orElse(null);
            ReviewReply reply = replyRepository.findByReviewId(review.getId()).orElse(null);
            return ReviewAssembler.toDetailDTO(review, append, reply);
        });
    }

    public ReviewableDTO checkReviewable(CheckReviewableQuery query) {
        ReviewableDTO dto = new ReviewableDTO();
        Optional<Review> existing = reviewRepository.findByOrderId(query.getOrderId());
        if (existing.isPresent()) {
            dto.setCanReview(false);
            dto.setExistingReviewId(existing.get().getId());
            Review review = existing.get();
            boolean canAppend = review.getStatus() == ReviewStatus.APPROVED
                    && review.getAppendTime() == null;
            if (canAppend) {
                try {
                    reviewDomainService.assertCanAppend(review, query.getUserId());
                    dto.setCanAppend(true);
                } catch (BusinessException ex) {
                    dto.setCanAppend(false);
                    dto.setReason(ex.getMessage());
                }
            } else {
                dto.setCanAppend(false);
            }
            dto.setReason("该订单已评价");
            return dto;
        }
        boolean canReview = orderGateway.isReviewable(query.getOrderId(), query.getUserId());
        dto.setCanReview(canReview);
        dto.setCanAppend(false);
        if (!canReview) {
            dto.setReason("订单状态不可评价");
        }
        return dto;
    }

    public ReviewStatistics getStatistics(ReviewStatisticsQuery query) {
        return cacheGateway.getStatistics(query.getTargetType(), query.getTargetId())
                .orElseGet(() -> ReviewStatistics.builder()
                        .targetType(query.getTargetType())
                        .targetId(query.getTargetId())
                        .reviewCount(0L)
                        .build());
    }

    private Review loadFullReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException(ReviewErrorCode.REVIEW_NOT_FOUND));
        review.getDimensions().clear();
        review.getDimensions().addAll(dimensionRepository.findByReviewId(reviewId));
        review.getTags().clear();
        review.getTags().addAll(tagRepository.findByReviewId(reviewId));
        review.getMedia().clear();
        review.getMedia().addAll(mediaRepository.findByReviewId(reviewId));
        return review;
    }
}
