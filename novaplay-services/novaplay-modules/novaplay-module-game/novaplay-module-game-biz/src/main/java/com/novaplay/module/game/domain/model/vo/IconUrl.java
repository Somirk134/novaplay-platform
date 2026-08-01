package com.novaplay.module.game.domain.model.vo;

import java.util.Objects;

/**
 * Optional icon URL value object.
 */
public final class IconUrl {

    private static final int MAX_LENGTH = 512;

    private final String value;

    private IconUrl(String value) {
        this.value = value;
    }

    public static IconUrl ofNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new com.novaplay.common.exception.ParameterException("图标 URL 长度不能超过 " + MAX_LENGTH);
        }
        return new IconUrl(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof IconUrl other && value.equals(other.value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
