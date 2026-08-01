package com.novaplay.module.marketing.domain.enums;

public enum TaskStatus {
    DRAFT,
    ONLINE,
    OFFLINE;

    public static TaskStatus from(String value) {
        if (value == null || value.isBlank()) {
            return DRAFT;
        }
        return TaskStatus.valueOf(value);
    }
}
