package com.novaplay.module.governance.domain.enums;

/**
 * Dictionary: gov.outbox_status
 */
public enum GovOutboxStatus {
    PENDING,
    SENT,
    DEAD;

    public static GovOutboxStatus from(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        return GovOutboxStatus.valueOf(value.trim());
    }
}
