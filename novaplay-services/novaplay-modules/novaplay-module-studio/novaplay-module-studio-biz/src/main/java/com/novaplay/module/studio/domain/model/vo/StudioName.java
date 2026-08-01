package com.novaplay.module.studio.domain.model.vo;

public record StudioName(String value) {
    public static StudioName ofNullable(String value) {
        return value == null ? null : new StudioName(value);
    }
}
