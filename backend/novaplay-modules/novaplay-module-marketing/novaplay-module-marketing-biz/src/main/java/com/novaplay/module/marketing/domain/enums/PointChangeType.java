package com.novaplay.module.marketing.domain.enums;

public enum PointChangeType {
    EARN,
    SPEND,
    FREEZE,
    UNFREEZE,
    EXPIRE;

    public static PointChangeType from(String value) {
        if (value == null || value.isBlank()) {
            return EARN;
        }
        return PointChangeType.valueOf(value);
    }
}
