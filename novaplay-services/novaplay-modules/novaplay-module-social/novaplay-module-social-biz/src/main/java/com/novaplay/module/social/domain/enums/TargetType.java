package com.novaplay.module.social.domain.enums;

public enum TargetType {
    POST,
    COMMENT;

    public static TargetType from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return TargetType.valueOf(value);
    }
}
