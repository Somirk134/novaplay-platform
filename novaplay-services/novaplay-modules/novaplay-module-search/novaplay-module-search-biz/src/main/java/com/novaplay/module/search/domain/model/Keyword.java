package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Keyword {
    private final String value;
    private final String normalizedValue;

    public static Keyword of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException(SearchErrorCode.KEYWORD_EMPTY);
        }
        String trimmed = raw.trim();
        return Keyword.builder().value(trimmed).normalizedValue(trimmed.toLowerCase()).build();
    }
}
