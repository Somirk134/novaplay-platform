package com.novaplay.module.payment.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

public final class PaymentCacheKeys {

    private PaymentCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "payment:";

    public static final String ORDER = PREFIX + "order:";
    public static final Duration ORDER_TTL = Duration.ofMinutes(15);

    public static final String REFUND = PREFIX + "refund:";
    public static final Duration REFUND_TTL = Duration.ofMinutes(15);

    public static final String NOTIFY = PREFIX + "notify:";
    public static final Duration NOTIFY_TTL = Duration.ofMinutes(10);

    public static final String CHANNEL = PREFIX + "channel:";
    public static final Duration CHANNEL_TTL = Duration.ofHours(1);

    public static final String IDEMPOTENT = PREFIX + "idempotent:";
    public static final Duration IDEMPOTENT_TTL = Duration.ofHours(24);

    public static final String DETAIL = PREFIX + "detail:";
    public static final Duration DETAIL_TTL = Duration.ofMinutes(15);

    public static String order(Long orderId) {
        return ORDER + orderId;
    }

    public static String refund(Long refundId) {
        return REFUND + refundId;
    }

    public static String notify(Long paymentId) {
        return NOTIFY + paymentId;
    }

    public static String channel(String channel) {
        return CHANNEL + channel;
    }

    public static String idempotent(String key) {
        return IDEMPOTENT + key;
    }

    public static String detail(Long paymentId) {
        return DETAIL + paymentId;
    }
}
