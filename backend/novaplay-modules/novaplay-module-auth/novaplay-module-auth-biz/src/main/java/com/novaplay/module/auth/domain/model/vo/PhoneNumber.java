package com.novaplay.module.auth.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Phone number value object (mainland CN mobile).
 *
 * <p>Holds the plaintext value inside the domain only; encryption and
 * hashing for persistence are infrastructure concerns.
 */
public final class PhoneNumber {

    private static final Pattern CN_MOBILE = Pattern.compile("^1[3-9]\\d{9}$");

    private final String value;

    private PhoneNumber(String value) {
        this.value = value;
    }

    public static PhoneNumber of(String value) {
        if (value == null || !CN_MOBILE.matcher(value).matches()) {
            throw new ParameterException("手机号格式不正确");
        }
        return new PhoneNumber(value);
    }

    public String value() {
        return value;
    }

    public String masked() {
        return value.substring(0, 3) + "****" + value.substring(7);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof PhoneNumber other && value.equals(other.value));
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
