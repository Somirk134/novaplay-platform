package com.novaplay.module.social.domain.enums;

public enum PostStatus {
    DRAFT,
    PENDING_AUDIT,
    PUBLISHED,
    REJECTED,
    HIDDEN,
    DELETED;

    public static PostStatus from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return PostStatus.valueOf(value);
    }
}
