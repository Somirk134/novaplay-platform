package com.novaplay.module.order.domain.service;

import com.novaplay.module.order.domain.enums.OrderStatus;

import java.util.EnumSet;
import java.util.Set;

public final class OrderSpecification {

    private static final Set<OrderStatus> ACTIVE_STATUSES = EnumSet.of(
            OrderStatus.PENDING_PAYMENT,
            OrderStatus.PAID,
            OrderStatus.PENDING_ACCEPT,
            OrderStatus.ACCEPTED,
            OrderStatus.IN_SERVICE,
            OrderStatus.PENDING_CONFIRM,
            OrderStatus.PENDING_REVIEW
    );

    private static final Set<OrderStatus> CANCELLABLE_STATUSES = EnumSet.of(
            OrderStatus.PENDING_PAYMENT,
            OrderStatus.PENDING_ACCEPT,
            OrderStatus.ACCEPTED
    );

    private OrderSpecification() {
    }

    public static boolean isActiveStatus(OrderStatus status) {
        return ACTIVE_STATUSES.contains(status);
    }

    public static boolean isCancellable(OrderStatus status) {
        return CANCELLABLE_STATUSES.contains(status);
    }

    public static boolean isOwnedByUser(Long orderUserId, Long operatorUserId) {
        return orderUserId != null && orderUserId.equals(operatorUserId);
    }

    public static boolean isOwnedByCompanion(Long orderCompanionId, Long operatorCompanionId) {
        return orderCompanionId != null && orderCompanionId.equals(operatorCompanionId);
    }
}
