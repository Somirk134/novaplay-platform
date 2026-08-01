package com.novaplay.module.marketing.domain.enums;

public enum CouponType {
    FULL_REDUCTION,
    DISCOUNT,
    FREE;

    public static CouponType from(String value) {
        if (value == null || value.isBlank()) {
            return FULL_REDUCTION;
        }
        return CouponType.valueOf(value);
    }
}
