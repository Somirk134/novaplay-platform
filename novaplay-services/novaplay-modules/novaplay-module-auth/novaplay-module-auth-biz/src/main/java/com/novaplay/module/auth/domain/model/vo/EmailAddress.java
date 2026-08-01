package com.novaplay.module.auth.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Email address value object.
 */
public final class EmailAddress {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final int MAX_LENGTH = 128;

    private final String value;

    private EmailAddress(String value) {
        this.value = value;
    }

    public static EmailAddress of(String value) {
        if (value == null || value.length() > MAX_LENGTH || !EMAIL.matcher(value).matches()) {
            throw new ParameterException("邮箱格式不正确");
        }
        return new EmailAddress(value.toLowerCase());
    }

    public String value() {
        return value;
    }

    public String masked() {
        int at = value.indexOf('@');
        String local = value.substring(0, at);
        String visible = local.length() <= 2 ? local.substring(0, 1) : local.substring(0, 2);
        return visible + "***" + value.substring(at);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof EmailAddress other && value.equals(other.value));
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
