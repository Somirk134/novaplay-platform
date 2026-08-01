package com.novaplay.module.marketing.domain.enums;

public enum ValidType {
    FIXED_DAYS,
    FIXED_RANGE;

    public static ValidType from(String value) {
        if (value == null || value.isBlank()) {
            return FIXED_DAYS;
        }
        return ValidType.valueOf(value);
    }
}
