package com.novaplay.module.studio.domain.model.vo;

public record Notice(String value) {
    public static Notice ofNullable(String value) {
        return value == null ? null : new Notice(value);
    }
}
