package com.novaplay.module.marketing.domain.enums;

public enum StatisticsDimension {
    COUPON,
    MEMBERSHIP,
    TASK,
    CHECKIN,
    INVITE;

    public static StatisticsDimension from(String value) {
        if (value == null || value.isBlank()) {
            return COUPON;
        }
        return StatisticsDimension.valueOf(value);
    }
}
