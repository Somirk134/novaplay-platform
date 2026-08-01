package com.novaplay.module.game.domain.model.vo;

import java.util.Objects;

/**
 * Optional cover image URL value object.
 */
public final class CoverUrl {

    private static final int MAX_LENGTH = 512;

    private final String value;

    private CoverUrl(String value) {
        this.value = value;
    }

    public static CoverUrl ofNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new com.novaplay.common.exception.ParameterException("封面 URL 长度不能超过 " + MAX_LENGTH);
        }
        return new CoverUrl(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof CoverUrl other && value.equals(other.value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
