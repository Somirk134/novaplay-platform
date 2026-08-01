package com.novaplay.module.order.api.event;

/**
 * Order domain event routing keys on the unified domain events exchange.
 */
public final class OrderEventTopics {

    private OrderEventTopics() {
    }

    public static final String CREATED = "order.created";
    public static final String PAID = "order.paid";
    public static final String ACCEPTED = "order.accepted";
    public static final String STARTED = "order.started";
    public static final String FINISHED = "order.finished";
    public static final String COMPLETED = "order.completed";
    public static final String CANCELLED = "order.cancelled";
    public static final String REFUND_APPLIED = "order.refund.applied";
    public static final String REFUND_SUCCESS = "order.refund.success";
    public static final String CLOSED = "order.closed";
    public static final String EXPIRED = "order.expired";
}
