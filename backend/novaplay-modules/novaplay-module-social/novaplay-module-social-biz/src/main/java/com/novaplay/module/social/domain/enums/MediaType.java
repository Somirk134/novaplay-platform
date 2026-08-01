package com.novaplay.module.social.domain.enums;

public enum MediaType {
    IMAGE,
    VIDEO,
    VOICE;

    public static MediaType from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return MediaType.valueOf(value);
    }
}
