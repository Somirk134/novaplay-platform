package com.novaplay.module.studio.domain.model.vo;

public record StudioNo(String value) {
    public static StudioNo of(String value) {
        return new StudioNo(value);
    }
}
