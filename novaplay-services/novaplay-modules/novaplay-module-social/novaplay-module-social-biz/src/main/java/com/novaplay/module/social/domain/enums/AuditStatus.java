package com.novaplay.module.social.domain.enums;

public enum AuditStatus {
    PENDING,
    APPROVED,
    REJECTED;

    public static AuditStatus from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return AuditStatus.valueOf(value);
    }
}
