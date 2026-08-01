package com.novaplay.module.user.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.vo.SecurityPassword;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pay/withdraw password policy: exactly six numeric digits.
 */
class SecurityPasswordPolicyTest {

    private final SecurityPasswordPolicy policy = new SecurityPasswordPolicy();

    @Test
    @DisplayName("six-digit numeric passwords pass validation")
    void valid() {
        assertDoesNotThrow(() -> policy.validate(SecurityPassword.of("123456")));
        assertDoesNotThrow(() -> policy.validate(SecurityPassword.of("000000")));
    }

    @Test
    @DisplayName("non-numeric or wrong-length passwords are rejected")
    void invalid() {
        assertViolation("12345");
        assertViolation("1234567");
        assertViolation("12a456");
        assertViolation("abcdef");
    }

    private void assertViolation(String raw) {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> policy.validate(SecurityPassword.of(raw)));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.SECURITY_PASSWORD_INVALID.getCode());
    }
}
