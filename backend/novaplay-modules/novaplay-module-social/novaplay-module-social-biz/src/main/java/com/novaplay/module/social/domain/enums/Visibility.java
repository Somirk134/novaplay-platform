package com.novaplay.module.social.domain.enums;

public enum Visibility {
    PUBLIC,
    FOLLOWERS,
    PRIVATE;

    public static Visibility from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return Visibility.valueOf(value);
    }
}
