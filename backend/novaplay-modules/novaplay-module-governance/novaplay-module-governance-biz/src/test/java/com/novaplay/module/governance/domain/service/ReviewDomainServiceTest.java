package com.novaplay.module.governance.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import com.novaplay.module.governance.domain.enums.ReviewStatus;
import com.novaplay.module.governance.domain.gateway.CompanionGateway;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.StudioGateway;
import com.novaplay.module.governance.domain.gateway.UserGateway;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.repository.ReviewRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewDomainServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private OrderGateway orderGateway;
    @Mock private UserGateway userGateway;
    @Mock private CompanionGateway companionGateway;
    @Mock private StudioGateway studioGateway;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    private ReviewDomainService service() {
        return new ReviewDomainService(reviewRepository, orderGateway, userGateway,
                companionGateway, studioGateway, clock);
    }

    @Test
    @DisplayName("assertCanCreate validates order and dependencies")
    void assertCanCreate_success() {
        when(userGateway.isActive(10L)).thenReturn(true);
        OrderGateway.OrderSnapshot order = new OrderGateway.OrderSnapshot(1L, 10L, 20L, 30L, "PENDING_REVIEW");
        when(orderGateway.getOrder(1L)).thenReturn(Optional.of(order));
        when(reviewRepository.existsByOrderId(1L)).thenReturn(false);
        when(companionGateway.exists(20L)).thenReturn(true);
        when(studioGateway.isActive(30L)).thenReturn(true);

        OrderGateway.OrderSnapshot result = service().assertCanCreate(1L, 10L);
        assertThat(result.companionId()).isEqualTo(20L);
    }

    @Test
    @DisplayName("assertCanCreate rejects duplicate review")
    void assertCanCreate_duplicate() {
        when(userGateway.isActive(10L)).thenReturn(true);
        OrderGateway.OrderSnapshot order = new OrderGateway.OrderSnapshot(1L, 10L, 20L, null, "PENDING_REVIEW");
        when(orderGateway.getOrder(1L)).thenReturn(Optional.of(order));
        when(reviewRepository.existsByOrderId(1L)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> service().assertCanCreate(1L, 10L));
        assertThat(ex.getCode()).isEqualTo(ReviewErrorCode.DUPLICATE_REVIEW.getCode());
    }

    @Test
    @DisplayName("assertCanAppend checks ownership and window")
    void assertCanAppend_success() {
        Review review = Review.builder()
                .id(1L).orderId(1L).userId(10L).companionId(20L)
                .status(ReviewStatus.APPROVED).overallScore(BigDecimal.valueOf(5))
                .likeCount(0).imageCount(0).anonymous(false)
                .dimensions(new java.util.ArrayList<>()).tags(new java.util.ArrayList<>())
                .media(new java.util.ArrayList<>()).build();
        when(orderGateway.getCompletedAt(1L)).thenReturn(LocalDateTime.now(clock).minusDays(1));

        service().assertCanAppend(review, 10L);
    }

    @Test
    @DisplayName("assertUserOwns rejects non-owner")
    void assertUserOwns_denied() {
        Review review = Review.builder()
                .id(1L).orderId(1L).userId(10L).companionId(20L)
                .status(ReviewStatus.PENDING).overallScore(BigDecimal.valueOf(5))
                .likeCount(0).imageCount(0).anonymous(false)
                .dimensions(new java.util.ArrayList<>()).tags(new java.util.ArrayList<>())
                .media(new java.util.ArrayList<>()).build();

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service().assertUserOwns(review, 99L));
        assertThat(ex.getCode()).isEqualTo(ReviewErrorCode.PERMISSION_DENIED.getCode());
    }
}
