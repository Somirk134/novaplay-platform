package com.novaplay.module.governance.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReviewErrorCode;
import com.novaplay.module.governance.domain.gateway.CompanionGateway;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.StudioGateway;
import com.novaplay.module.governance.domain.gateway.UserGateway;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.domain.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import java.time.Clock;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class ReviewDomainService {
    public static final int APPEND_WINDOW_DAYS = 30;

    private final ReviewRepository reviewRepository;
    private final OrderGateway orderGateway;
    private final UserGateway userGateway;
    private final CompanionGateway companionGateway;
    private final StudioGateway studioGateway;
    private final Clock clock;

    public OrderGateway.OrderSnapshot assertCanCreate(Long orderId, Long userId) {
        if (!userGateway.isActive(userId)) {
            throw new BusinessException(ReviewErrorCode.USER_NOT_ACTIVE);
        }
        OrderGateway.OrderSnapshot order = orderGateway.getOrder(orderId)
                .orElseThrow(() -> new BusinessException(ReviewErrorCode.ORDER_NOT_FOUND));
        if (!order.userId().equals(userId)) {
            throw new BusinessException(ReviewErrorCode.PERMISSION_DENIED);
        }
        if (!"PENDING_REVIEW".equals(order.status())) {
            throw new BusinessException(ReviewErrorCode.ORDER_NOT_REVIEWABLE);
        }
        if (reviewRepository.existsByOrderId(orderId)) {
            throw new BusinessException(ReviewErrorCode.DUPLICATE_REVIEW);
        }
        if (!companionGateway.exists(order.companionId())) {
            throw new BusinessException(ReviewErrorCode.COMPANION_NOT_FOUND);
        }
        if (order.studioId() != null && !studioGateway.isActive(order.studioId())) {
            throw new BusinessException(ReviewErrorCode.STUDIO_NOT_ACTIVE);
        }
        return order;
    }

    public void assertCanAppend(Review review, Long userId) {
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(ReviewErrorCode.PERMISSION_DENIED);
        }
        LocalDateTime completedAt = orderGateway.getCompletedAt(review.getOrderId());
        if (completedAt == null) {
            throw new BusinessException(ReviewErrorCode.APPEND_NOT_ALLOWED);
        }
        LocalDateTime deadline = completedAt.plusDays(APPEND_WINDOW_DAYS);
        if (LocalDateTime.now(clock).isAfter(deadline)) {
            throw new BusinessException(ReviewErrorCode.APPEND_WINDOW_EXPIRED);
        }
    }

    public void assertUserOwns(Review review, Long userId) {
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(ReviewErrorCode.PERMISSION_DENIED);
        }
    }
}
