package com.novaplay.module.companion.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;

public record CompanionNo(String value) {
    public CompanionNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND);
        }
    }

    public static CompanionNo of(String value) {
        return new CompanionNo(value);
    }
}
