package com.novaplay.module.order.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

public final class OrderCacheKeys {

    private OrderCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "order:";

    public static final String DETAIL = PREFIX + "detail:";
    public static final Duration DETAIL_TTL = Duration.ofMinutes(15);

    public static final String LIST = PREFIX + "list:";
    public static final Duration LIST_TTL = Duration.ofMinutes(10);

    public static final String USER = PREFIX + "user:";
    public static final Duration USER_TTL = Duration.ofMinutes(10);

    public static final String COMPANION = PREFIX + "companion:";
    public static final Duration COMPANION_TTL = Duration.ofMinutes(10);

    public static final String STUDIO = PREFIX + "studio:";
    public static final Duration STUDIO_TTL = Duration.ofMinutes(10);

    public static final String STATISTICS = PREFIX + "statistics:";
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);

    public static String detail(Long orderId) {
        return DETAIL + orderId;
    }

    public static String list(Long userId, Long companionId, Long studioId) {
        return LIST + userId + ":" + companionId + ":" + studioId;
    }

    public static String user(Long userId) {
        return USER + userId;
    }

    public static String companion(Long companionId) {
        return COMPANION + companionId;
    }

    public static String studio(Long studioId) {
        return STUDIO + studioId;
    }

    public static String statistics(Long userId, Long companionId, Long studioId) {
        return STATISTICS + userId + ":" + companionId + ":" + studioId;
    }
}
