package com.novaplay.module.marketing.api.event;

/**
 * Marketing domain outbound routing keys (frozen per docs/002 §24.5.4).
 */
public final class MarketingEventTopics {
    private MarketingEventTopics() {}
    public static final String COUPON_TEMPLATE_CHANGED = "marketing.coupon.template.changed";
    public static final String COUPON_ISSUED = "marketing.coupon.issued";
    public static final String COUPON_CLAIMED = "marketing.coupon.claimed";
    public static final String COUPON_REDEEMED = "marketing.coupon.redeemed";
    public static final String MEMBERSHIP_CHANGED = "marketing.membership.changed";
    public static final String GROWTH_LEVEL_CHANGED = "marketing.growth.level.changed";
    public static final String USER_GROWTH_CHANGED = "marketing.growth.user.changed";
    public static final String TASK_COMPLETED = "marketing.task.completed";
    public static final String TASK_REWARDED = "marketing.task.rewarded";
    public static final String CHECKIN_COMPLETED = "marketing.checkin.completed";
    public static final String INVITE_SUCCEEDED = "marketing.invite.succeeded";
    public static final String POINT_CHANGED = "marketing.point.changed";
    public static final String STATISTICS_CHANGED = "marketing.statistics.changed";
}
