package com.novaplay.module.order.domain.enums;

/**
 * Order status per 003 §4.3 order.status dictionary.
 */
public enum OrderStatus {
    CREATED,
    PENDING_PAYMENT,
    PAID,
    PENDING_ACCEPT,
    ACCEPTED,
    IN_SERVICE,
    PENDING_CONFIRM,
    PENDING_REVIEW,
    COMPLETED,
    CANCELLED,
    REFUNDING,
    REFUNDED,
    REJECTED,
    DISPUTING,
    CLOSED,
    EXPIRED
}
