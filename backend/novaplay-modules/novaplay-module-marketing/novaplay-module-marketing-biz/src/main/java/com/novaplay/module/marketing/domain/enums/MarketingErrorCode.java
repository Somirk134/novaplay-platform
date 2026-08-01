package com.novaplay.module.marketing.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum MarketingErrorCode implements ErrorCode {
    COUPON_NOT_FOUND(101001, "优惠券不存在"),
    COUPON_EXPIRED(101002, "优惠券已过期"),
    COUPON_NOT_APPLICABLE(101003, "不满足使用条件"),
    COUPON_STOCK_INSUFFICIENT(101004, "库存不足"),
    COUPON_ALREADY_CLAIMED(101005, "已领取"),
    COUPON_LOCK_FAILED(101006, "锁定失败"),
    COUPON_STATUS_INVALID(101007, "状态不允许操作"),
    MEMBERSHIP_NOT_FOUND(101008, "会员记录不存在"),
    MEMBERSHIP_ALREADY_ACTIVE(101009, "已有有效会员"),
    TASK_NOT_FOUND(101010, "任务不存在"),
    TASK_ALREADY_REWARDED(101011, "奖励已发放"),
    CHECKIN_ALREADY_DONE(101012, "今日已签到"),
    INVITE_QUOTA_EXCEEDED(101013, "邀请次数超限"),
    POINT_INSUFFICIENT(101014, "积分不足"),
    DUPLICATE_IDEMPOTENT(101015, "幂等重复");

    private final int code;
    private final String message;

    MarketingErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
