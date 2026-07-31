package com.novaplay.module.auth.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

/**
 * Raw (plaintext) password value object.
 *
 * <p>Never persisted and never logged; complexity rules are enforced by
 * {@code PasswordPolicy}. {@link #toString()} is masked defensively.
 */
public final class RawPassword {

    private final String value;

    private RawPassword(String value) {
        this.value = value;
    }

    public static RawPassword of(String value) {
        if (value == null || value.isBlank()) {
            throw new ParameterException("密码不能为空");
        }
        return new RawPassword(value);
    }

    public String value() {
        return value;
    }

    public int length() {
        return value.length();
    }

    @Override
    public String toString() {
        return "RawPassword(****)";
    }
}
