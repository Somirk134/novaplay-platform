package com.novaplay.module.companion.domain.model.vo;

public record AvatarUrl(String value) {
    public static AvatarUrl ofNullable(String value) {
        return value == null ? null : new AvatarUrl(value);
    }
}
