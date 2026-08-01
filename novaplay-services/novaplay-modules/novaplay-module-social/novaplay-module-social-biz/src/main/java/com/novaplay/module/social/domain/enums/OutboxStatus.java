package com.novaplay.module.social.domain.enums;

public enum OutboxStatus {
    PENDING,
    SENT,
    FAILED;

    public static OutboxStatus from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return OutboxStatus.valueOf(value);
    }
}
