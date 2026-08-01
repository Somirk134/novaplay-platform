package com.novaplay.module.operation.domain.model;

public final class SensitiveWordFactory {
    private SensitiveWordFactory() {}

    public static SensitiveWord create(String word, String category, String level) {
        return SensitiveWord.create(word, category, level);
    }
}
