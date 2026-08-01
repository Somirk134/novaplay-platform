package com.novaplay.module.game.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Category business code value object (game_category.category_code).
 */
public final class CategoryCode {

    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 32;
    private static final Pattern PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");

    private final String value;

    private CategoryCode(String value) {
        this.value = value;
    }

    public static CategoryCode of(String value) {
        if (value == null || value.isBlank()) {
            throw new ParameterException("分类编码不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
            throw new ParameterException("分类编码长度必须在 " + MIN_LENGTH + "-" + MAX_LENGTH + " 个字符之间");
        }
        if (!PATTERN.matcher(trimmed).matches()) {
            throw new ParameterException("分类编码只能包含字母、数字、下划线和连字符");
        }
        return new CategoryCode(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof CategoryCode other && value.equals(other.value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
