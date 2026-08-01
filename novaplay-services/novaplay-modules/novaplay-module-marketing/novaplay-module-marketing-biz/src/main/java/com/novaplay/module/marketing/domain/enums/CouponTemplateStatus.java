package com.novaplay.module.marketing.domain.enums;

public enum CouponTemplateStatus {
    DRAFT,
    ENABLED,
    DISABLED;

    public static CouponTemplateStatus from(String value) {
        if (value == null || value.isBlank()) {
            return DRAFT;
        }
        return CouponTemplateStatus.valueOf(value);
    }
}
