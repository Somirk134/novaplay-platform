package com.novaplay.module.marketing.application.support;

import java.time.Duration;
import java.time.LocalDate;

public final class MarketingCacheKeys {
    private MarketingCacheKeys() {}

    public static final Duration TEMPLATE_TTL = Duration.ofMinutes(15);
    public static final Duration ISSUE_TTL = Duration.ofMinutes(15);
    public static final Duration USER_COUPON_TTL = Duration.ofMinutes(10);
    public static final Duration MEMBERSHIP_TTL = Duration.ofMinutes(30);
    public static final Duration LEVEL_TTL = Duration.ofHours(1);
    public static final Duration GROWTH_TTL = Duration.ofMinutes(15);
    public static final Duration TASK_TTL = Duration.ofMinutes(15);
    public static final Duration TASK_RECORD_TTL = Duration.ofMinutes(10);
    public static final Duration CHECKIN_STREAK_TTL = Duration.ofDays(7);
    public static final Duration INVITE_QUOTA_TTL = Duration.ofHours(24);
    public static final Duration POINT_TTL = Duration.ofMinutes(15);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration MQ_IDEMPOTENT_TTL = Duration.ofHours(24);

    public static String couponTemplate(Long templateId) { return "mkt:coupon:template:" + templateId; }
    public static String couponIssue(Long issueId) { return "mkt:coupon:issue:" + issueId; }
    public static String couponStock(Long issueId) { return "mkt:coupon:stock:" + issueId; }
    public static String userCoupons(Long userId) { return "mkt:coupon:user:" + userId; }
    public static String couponLock(Long userCouponId) { return "mkt:lock:coupon:" + userCouponId; }
    public static String membership(Long userId) { return "mkt:membership:" + userId; }
    public static String membershipLevel(String levelCode) { return "mkt:membership:level:" + levelCode; }
    public static String growthLevel(String levelCode) { return "mkt:growth:level:" + levelCode; }
    public static String userGrowth(Long userId) { return "mkt:growth:user:" + userId; }
    public static String task(Long taskId) { return "mkt:task:" + taskId; }
    public static String taskRecords(Long userId) { return "mkt:task:record:" + userId; }
    public static String checkInMark(Long userId, LocalDate date) { return "mkt:checkin:" + userId + ":" + date; }
    public static String checkInStreak(Long userId) { return "mkt:checkin:streak:" + userId; }
    public static String inviteQuota(Long userId, String quotaType) { return "mkt:invite:quota:" + userId + ":" + quotaType; }
    public static String pointAccount(Long userId) { return "mkt:point:account:" + userId; }
    public static String statistics(String dimension, String key) { return "mkt:statistics:" + dimension + ":" + key; }
    public static String mqIdempotent(String eventId) { return "mkt:mq:idempotent:" + eventId; }
}
