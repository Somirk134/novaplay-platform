package com.novaplay.module.search.domain.enums;

public enum SearchType {
    GLOBAL, GAME, COMPANION, SERVICE, STUDIO, REVIEW;

    public static SearchType from(String value) {
        if (value == null || value.isBlank()) return GLOBAL;
        return SearchType.valueOf(value.toUpperCase());
    }
}
