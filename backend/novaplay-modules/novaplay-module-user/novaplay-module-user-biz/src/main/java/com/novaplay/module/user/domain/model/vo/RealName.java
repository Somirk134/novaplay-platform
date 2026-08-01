package com.novaplay.module.user.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;

/**
 * Real (legal) name value object; masks all but the family name in
 * {@code toString} to avoid accidental leakage.
 */
public final class RealName {

    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 64;

    private final String value;

    private RealName(String value) {
        this.value = value;
    }

    public static RealName of(String value) {
        if (value == null || value.isBlank()) {
            throw new ParameterException("姓名不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
            throw new ParameterException("姓名长度必须在 " + MIN_LENGTH + "-" + MAX_LENGTH + " 个字符之间");
        }
        return new RealName(trimmed);
    }

    public String value() {
        return value;
    }

    public String masked() {
        return value.charAt(0) + "*".repeat(value.length() - 1);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof RealName other && value.equals(other.value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return masked();
    }
}
