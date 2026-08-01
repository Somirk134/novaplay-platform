package com.novaplay.module.social.domain.enums;

public enum TopicStatus {
    ONLINE,
    OFFLINE;

    public static TopicStatus from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return TopicStatus.valueOf(value);
    }
}
