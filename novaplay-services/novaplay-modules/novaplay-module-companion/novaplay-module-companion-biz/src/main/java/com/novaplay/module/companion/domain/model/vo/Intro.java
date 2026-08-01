package com.novaplay.module.companion.domain.model.vo;

public record Intro(String value) {
    public static Intro ofNullable(String value) {
        return value == null ? null : new Intro(value);
    }
}
