package com.novaplay.module.order.domain.gateway;

public interface ReviewGateway {

    boolean hasReview(Long orderId);

    void notifyPendingReview(Long orderId, Long userId, Long companionId);
}
