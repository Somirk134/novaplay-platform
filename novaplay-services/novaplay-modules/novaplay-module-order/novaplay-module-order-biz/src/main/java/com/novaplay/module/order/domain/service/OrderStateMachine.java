package com.novaplay.module.order.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.domain.enums.OrderErrorCode;
import com.novaplay.module.order.domain.enums.OrderStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        TRANSITIONS.put(OrderStatus.CREATED, EnumSet.of(OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED));
        TRANSITIONS.put(OrderStatus.PENDING_PAYMENT, EnumSet.of(
                OrderStatus.PAID, OrderStatus.CANCELLED, OrderStatus.EXPIRED));
        TRANSITIONS.put(OrderStatus.PAID, EnumSet.of(OrderStatus.PENDING_ACCEPT, OrderStatus.REFUNDING));
        TRANSITIONS.put(OrderStatus.PENDING_ACCEPT, EnumSet.of(
                OrderStatus.ACCEPTED, OrderStatus.REJECTED, OrderStatus.CANCELLED, OrderStatus.EXPIRED));
        TRANSITIONS.put(OrderStatus.REJECTED, EnumSet.of(OrderStatus.REFUNDING));
        TRANSITIONS.put(OrderStatus.ACCEPTED, EnumSet.of(OrderStatus.IN_SERVICE, OrderStatus.CANCELLED));
        TRANSITIONS.put(OrderStatus.IN_SERVICE, EnumSet.of(OrderStatus.PENDING_CONFIRM, OrderStatus.DISPUTING));
        TRANSITIONS.put(OrderStatus.PENDING_CONFIRM, EnumSet.of(OrderStatus.PENDING_REVIEW, OrderStatus.DISPUTING));
        TRANSITIONS.put(OrderStatus.PENDING_REVIEW, EnumSet.of(OrderStatus.COMPLETED));
        TRANSITIONS.put(OrderStatus.COMPLETED, EnumSet.of(OrderStatus.DISPUTING, OrderStatus.CLOSED));
        TRANSITIONS.put(OrderStatus.DISPUTING, EnumSet.of(OrderStatus.REFUNDING, OrderStatus.COMPLETED));
        TRANSITIONS.put(OrderStatus.REFUNDING, EnumSet.of(OrderStatus.REFUNDED));
        TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.of(OrderStatus.REFUNDING));
        TRANSITIONS.put(OrderStatus.EXPIRED, EnumSet.of(OrderStatus.CLOSED));
        TRANSITIONS.put(OrderStatus.REFUNDED, EnumSet.of(OrderStatus.CLOSED));
    }

    private OrderStateMachine() {
    }

    public static void assertTransition(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = TRANSITIONS.getOrDefault(from, Set.of());
        if (!allowed.contains(to)) {
            throw new BusinessException(OrderErrorCode.INVALID_STATUS_TRANSITION);
        }
    }

    public static boolean canTransition(OrderStatus from, OrderStatus to) {
        return TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }
}
