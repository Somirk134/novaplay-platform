package com.novaplay.module.marketing.domain.enums;

public enum CouponStatus {
    AVAILABLE,
    LOCKED,
    USED,
    EXPIRED,
    CANCELLED;

    public static CouponStatus from(String value) {
        if (value == null || value.isBlank()) {
            return AVAILABLE;
        }
        return CouponStatus.valueOf(value);
    }
}
