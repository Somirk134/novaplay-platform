package com.novaplay.module.social.domain.enums;

public enum FollowType {
    USER,
    COMPANION,
    STUDIO;

    public static FollowType from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return FollowType.valueOf(value);
    }
}
