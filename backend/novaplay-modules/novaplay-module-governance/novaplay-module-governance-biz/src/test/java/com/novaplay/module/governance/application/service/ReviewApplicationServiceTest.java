package com.novaplay.module.governance.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.governance.application.command.ApproveReviewCommand;
import com.novaplay.module.governance.application.command.CreateReviewCommand;
import com.novaplay.module.governance.domain.enums.ReviewStatus;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.repository.*;
import com.novaplay.module.governance.domain.service.ReviewDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewApplicationServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private ReviewDimensionRepository dimensionRepository;
    @Mock private ReviewTagRepository tagRepository;
    @Mock private ReviewMediaRepository mediaRepository;
    @Mock private ReviewAppendRepository appendRepository;
    @Mock private ReviewReplyRepository replyRepository;
    @Mock private ReviewLikeRepository likeRepository;
    @Mock private ReviewReportRepository reportRepository;
    @Mock private ReviewDomainService reviewDomainService;
    @Mock private ReviewCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    private ReviewApplicationService service() {
        return new ReviewApplicationService(reviewRepository, dimensionRepository, tagRepository,
                mediaRepository, appendRepository, replyRepository, likeRepository, reportRepository,
                reviewDomainService, cacheGateway, eventPublisher, clock);
    }

    @Test
    @DisplayName("create persists review and publishes event")
    void create() {
        OrderGateway.OrderSnapshot order = new OrderGateway.OrderSnapshot(1L, 10L, 20L, null, "PENDING_REVIEW");
        when(reviewDomainService.assertCanCreate(1L, 10L)).thenReturn(order);
        when(reviewRepository.save(any())).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            return Review.builder()
                    .id(100L).orderId(r.getOrderId()).userId(r.getUserId())
                    .companionId(r.getCompanionId()).status(ReviewStatus.PENDING)
                    .overallScore(r.getOverallScore()).likeCount(0).imageCount(0)
                    .anonymous(r.isAnonymous()).dimensions(r.getDimensions())
                    .tags(r.getTags()).media(r.getMedia()).createdAt(LocalDateTime.now(clock))
                    .build();
        });

        CreateReviewCommand cmd = new CreateReviewCommand();
        cmd.setOrderId(1L);
        cmd.setUserId(10L);
        cmd.setOverallScore(BigDecimal.valueOf(5));

        Long reviewId = service().create(cmd);
        assertThat(reviewId).isEqualTo(100L);
        verify(dimensionRepository).saveBatch(eq(100L), any());
        verify(eventPublisher).publish(any());
    }

    @Test
    @DisplayName("approve publishes approved event")
    void approve() {
        Review review = Review.builder()
                .id(1L).orderId(1L).userId(10L).companionId(20L)
                .status(ReviewStatus.PENDING).overallScore(BigDecimal.valueOf(5))
                .likeCount(0).imageCount(0).anonymous(false)
                .dimensions(new java.util.ArrayList<>()).tags(new java.util.ArrayList<>())
                .media(new java.util.ArrayList<>()).build();
        when(reviewRepository.findById(1L)).thenReturn(java.util.Optional.of(review));

        ApproveReviewCommand cmd = new ApproveReviewCommand();
        cmd.setReviewId(1L);
        cmd.setAuditorId(99L);
        service().approve(cmd);

        verify(reviewRepository).update(any());
        verify(eventPublisher).publish(any());
    }
}
