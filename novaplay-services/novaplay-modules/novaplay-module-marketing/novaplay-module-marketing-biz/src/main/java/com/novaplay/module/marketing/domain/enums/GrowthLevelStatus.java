package com.novaplay.module.marketing.domain.enums;

public enum GrowthLevelStatus {
    ENABLED,
    DISABLED;

    public static GrowthLevelStatus from(String value) {
        if (value == null || value.isBlank()) {
            return ENABLED;
        }
        return GrowthLevelStatus.valueOf(value);
    }
}
