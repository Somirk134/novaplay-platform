package com.novaplay.module.user.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Nickname value object (user_user.nickname, VARCHAR(64)).
 */
public final class Nickname {

    private static final int MIN_LENGTH = 1;
    private static final int MAX_LENGTH = 32;
    private static final Pattern FORBIDDEN = Pattern.compile("[\\s\\u0000-\\u001f]");

    private final String value;

    private Nickname(String value) {
        this.value = value;
    }

    public static Nickname of(String value) {
        if (value == null) {
            throw new ParameterException("昵称不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
            throw new ParameterException("昵称长度必须在 " + MIN_LENGTH + "-" + MAX_LENGTH + " 个字符之间");
        }
        if (FORBIDDEN.matcher(trimmed).find()) {
            throw new ParameterException("昵称不能包含空白或控制字符");
        }
        return new Nickname(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Nickname other && value.equals(other.value));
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
