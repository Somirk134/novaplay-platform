package com.novaplay.module.social.domain.enums;

public enum CommentStatus {
    NORMAL,
    DELETED,
    HIDDEN;

    public static CommentStatus from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return CommentStatus.valueOf(value);
    }
}
