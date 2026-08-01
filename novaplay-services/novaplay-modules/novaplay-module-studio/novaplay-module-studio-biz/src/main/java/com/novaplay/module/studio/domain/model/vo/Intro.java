package com.novaplay.module.studio.domain.model.vo;

public record Intro(String value) {
    public static Intro ofNullable(String value) {
        return value == null ? null : new Intro(value);
    }
}
