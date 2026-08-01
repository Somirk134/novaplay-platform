package com.novaplay.module.studio.domain.model.vo;

public record LogoUrl(String value) {
    public static LogoUrl ofNullable(String value) {
        return value == null ? null : new LogoUrl(value);
    }
}
