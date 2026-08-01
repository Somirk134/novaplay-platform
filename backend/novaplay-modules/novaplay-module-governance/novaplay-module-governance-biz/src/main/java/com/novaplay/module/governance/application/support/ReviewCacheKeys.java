package com.novaplay.module.governance.application.support;

import com.novaplay.common.constant.CacheKeyConstants;
import java.time.Duration;

public final class ReviewCacheKeys {
    private ReviewCacheKeys() {}
    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "review:";
    public static final String PREFIX_PATTERN = PREFIX;

    public static final Duration DETAIL_TTL = Duration.ofMinutes(15);
    public static final Duration LIST_TTL = Duration.ofMinutes(10);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration LIKE_TTL = Duration.ofMinutes(30);
    public static final Duration REPLY_TTL = Duration.ofMinutes(15);
    public static final Duration REPORT_TTL = Duration.ofHours(24);

    public static String detail(Long reviewId) { return PREFIX + "detail:" + reviewId; }
    public static String listCompanion(Long companionId, String sort, int page) {
        return PREFIX + "list:" + companionId + ":" + sort + ":" + page;
    }
    public static String listStudio(Long studioId, String sort, int page) {
        return PREFIX + "list:studio:" + studioId + ":" + sort + ":" + page;
    }
    public static String listUser(Long userId, int page) { return PREFIX + "list:user:" + userId + ":" + page; }
    public static String statistics(String targetType, Long targetId) {
        return PREFIX + "statistics:" + targetType + ":" + targetId;
    }
    public static String likeCount(Long reviewId) { return PREFIX + "like:" + reviewId; }
    public static String likeUser(Long userId) { return PREFIX + "like:user:" + userId; }
    public static String hot(Long companionId) { return PREFIX + "hot:" + companionId; }
    public static String reply(Long reviewId) { return PREFIX + "reply:" + reviewId; }
    public static String reportPending(Long reviewId) { return PREFIX + "report:pending:" + reviewId; }
}
