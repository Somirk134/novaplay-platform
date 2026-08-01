package com.novaplay.module.marketing.domain.enums;

public enum OutboxStatus {
    PENDING,
    SENT,
    FAILED,
    DEAD;

    public static OutboxStatus from(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        return OutboxStatus.valueOf(value);
    }
}
