package com.novaplay.module.marketing.domain.enums;

public enum TaskRecordStatus {
    IN_PROGRESS,
    COMPLETED,
    REWARDED,
    EXPIRED;

    public static TaskRecordStatus from(String value) {
        if (value == null || value.isBlank()) {
            return IN_PROGRESS;
        }
        return TaskRecordStatus.valueOf(value);
    }
}
