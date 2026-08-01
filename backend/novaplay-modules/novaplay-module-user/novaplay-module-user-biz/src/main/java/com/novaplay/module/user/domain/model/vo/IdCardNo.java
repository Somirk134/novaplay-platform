package com.novaplay.module.user.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Mainland CN identity card number value object. Validates the 18-digit
 * format including the checksum digit; never exposes the raw value in
 * {@code toString}.
 */
public final class IdCardNo {

    private static final Pattern FORMAT = Pattern.compile("^\\d{17}[0-9Xx]$");
    private static final int[] WEIGHTS = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    private static final char[] CHECK_CODES = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};

    private final String value;

    private IdCardNo(String value) {
        this.value = value;
    }

    public static IdCardNo of(String value) {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new ParameterException("身份证号格式不正确");
        }
        String normalized = value.toUpperCase();
        if (checksum(normalized) != normalized.charAt(17)) {
            throw new ParameterException("身份证号校验位不正确");
        }
        return new IdCardNo(normalized);
    }

    private static char checksum(String idCard) {
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (idCard.charAt(i) - '0') * WEIGHTS[i];
        }
        return CHECK_CODES[sum % 11];
    }

    public String value() {
        return value;
    }

    public String masked() {
        return value.substring(0, 4) + "**********" + value.substring(14);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof IdCardNo other && value.equals(other.value));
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
