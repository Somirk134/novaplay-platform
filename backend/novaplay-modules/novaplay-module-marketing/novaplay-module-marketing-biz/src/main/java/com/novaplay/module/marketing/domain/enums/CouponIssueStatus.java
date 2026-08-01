package com.novaplay.module.marketing.domain.enums;

public enum CouponIssueStatus {
    DRAFT,
    ONLINE,
    OFFLINE;

    public static CouponIssueStatus from(String value) {
        if (value == null || value.isBlank()) {
            return DRAFT;
        }
        return CouponIssueStatus.valueOf(value);
    }
}
