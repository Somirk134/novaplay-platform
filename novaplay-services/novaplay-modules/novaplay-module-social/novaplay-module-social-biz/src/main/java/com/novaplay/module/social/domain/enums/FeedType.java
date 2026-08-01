package com.novaplay.module.social.domain.enums;

public enum FeedType {
    FOLLOWING,
    HOT,
    LATEST,
    MY;

    public static FeedType from(String value) {
        if (value == null || value.isBlank()) {
            return values()[0];
        }
        return FeedType.valueOf(value);
    }
}
