package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.model.SensitiveWord;

public final class SensitiveWordSpecification {
    private SensitiveWordSpecification() {}

    public static boolean isEnabled(SensitiveWord word) {
        return word != null && !word.isDeleted() && word.isEnabled();
    }
}
