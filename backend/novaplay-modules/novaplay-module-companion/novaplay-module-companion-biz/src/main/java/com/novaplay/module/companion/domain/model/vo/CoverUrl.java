package com.novaplay.module.companion.domain.model.vo;

public record CoverUrl(String value) {
    public static CoverUrl ofNullable(String value) {
        return value == null ? null : new CoverUrl(value);
    }
}
