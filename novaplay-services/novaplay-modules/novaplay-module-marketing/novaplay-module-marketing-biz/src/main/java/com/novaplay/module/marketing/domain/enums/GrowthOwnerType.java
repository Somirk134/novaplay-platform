package com.novaplay.module.marketing.domain.enums;

public enum GrowthOwnerType {
    USER,
    COMPANION;

    public static GrowthOwnerType from(String value) {
        if (value == null || value.isBlank()) {
            return USER;
        }
        return GrowthOwnerType.valueOf(value);
    }
}
