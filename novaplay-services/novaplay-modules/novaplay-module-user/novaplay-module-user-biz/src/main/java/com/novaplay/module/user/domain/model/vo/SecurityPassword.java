package com.novaplay.module.user.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;

/**
 * Raw pay/withdraw password value object (BCrypt-hashed before persistence).
 */
public final class SecurityPassword {

    private final String value;

    private SecurityPassword(String value) {
        this.value = value;
    }

    public static SecurityPassword of(String value) {
        if (value == null || value.isBlank()) {
            throw new ParameterException("安全密码不能为空");
        }
        return new SecurityPassword(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SecurityPassword that = (SecurityPassword) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
