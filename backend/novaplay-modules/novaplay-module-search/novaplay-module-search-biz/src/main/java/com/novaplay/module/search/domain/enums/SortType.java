package com.novaplay.module.search.domain.enums;

public enum SortType {
    RELEVANCE, PRICE_ASC, PRICE_DESC, RATING_DESC, ORDER_COUNT_DESC, UPDATE_TIME_DESC;

    public static SortType from(String value) {
        if (value == null || value.isBlank()) return RELEVANCE;
        return SortType.valueOf(value.toUpperCase());
    }
}
