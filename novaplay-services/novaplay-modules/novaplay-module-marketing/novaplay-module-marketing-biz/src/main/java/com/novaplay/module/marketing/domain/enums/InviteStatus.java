package com.novaplay.module.marketing.domain.enums;

public enum InviteStatus {
    PENDING,
    SUCCESS,
    EXPIRED;

    public static InviteStatus from(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        return InviteStatus.valueOf(value);
    }
}
