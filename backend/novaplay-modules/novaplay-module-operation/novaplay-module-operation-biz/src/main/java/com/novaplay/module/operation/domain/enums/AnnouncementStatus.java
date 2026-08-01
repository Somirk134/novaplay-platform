package com.novaplay.module.operation.domain.enums;

public enum AnnouncementStatus {
    DRAFT, PUBLISHED, WITHDRAWN;

    public static AnnouncementStatus from(String value) {
        return value == null ? DRAFT : AnnouncementStatus.valueOf(value);
    }
}
