package com.novaplay.module.marketing.domain.enums;

public enum MembershipStatus {
    PENDING,
    ACTIVE,
    EXPIRED,
    CANCELLED;

    public static MembershipStatus from(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        return MembershipStatus.valueOf(value);
    }
}
