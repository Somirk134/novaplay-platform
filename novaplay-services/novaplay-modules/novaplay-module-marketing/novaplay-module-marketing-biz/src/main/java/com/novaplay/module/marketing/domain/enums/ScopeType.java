package com.novaplay.module.marketing.domain.enums;

public enum ScopeType {
    ALL,
    GAME,
    COMPANION,
    SERVICE;

    public static ScopeType from(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }
        return ScopeType.valueOf(value);
    }
}
