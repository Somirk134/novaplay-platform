package com.novaplay.module.governance.domain.gateway;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OrderGateway {
    Optional<OrderSnapshot> getOrder(Long orderId);
    boolean isReviewable(Long orderId, Long userId);
    LocalDateTime getCompletedAt(Long orderId);

    record OrderSnapshot(Long orderId, Long userId, Long companionId, Long studioId, String status) {}
}
