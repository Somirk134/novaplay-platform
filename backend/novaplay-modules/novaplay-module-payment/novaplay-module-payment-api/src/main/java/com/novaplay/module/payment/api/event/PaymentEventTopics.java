package com.novaplay.module.payment.api.event;

/**
 * Payment domain event routing keys on the unified domain events exchange.
 */
public final class PaymentEventTopics {

    private PaymentEventTopics() {
    }

    public static final String CREATED = "payment.created";
    public static final String SUCCESS = "payment.success";
    public static final String FAILED = "payment.failed";
    public static final String CLOSED = "payment.closed";
    public static final String REFUND_CREATED = "payment.refund.created";
    public static final String REFUND_SUCCESS = "payment.refund.success";
    public static final String REFUND_FAILED = "payment.refund.failed";
    public static final String NOTIFY_RECEIVED = "payment.notify.received";
}
