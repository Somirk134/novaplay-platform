package com.novaplay.module.search.domain.enums;

public enum TargetType {
    COMPANION, SERVICE, USER;

    public static TargetType from(String value) {
        return TargetType.valueOf(value.toUpperCase());
    }
}
