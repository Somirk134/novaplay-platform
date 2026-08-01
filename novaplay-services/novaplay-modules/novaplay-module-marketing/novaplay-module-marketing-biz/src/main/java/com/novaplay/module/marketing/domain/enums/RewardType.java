package com.novaplay.module.marketing.domain.enums;

public enum RewardType {
    COUPON,
    POINT,
    GROWTH,
    MEMBERSHIP,
    TASK;

    public static RewardType from(String value) {
        if (value == null || value.isBlank()) {
            return COUPON;
        }
        return RewardType.valueOf(value);
    }
}
