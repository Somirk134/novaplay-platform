package com.novaplay.module.auth.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Password complexity policy: 8-32 chars, at least one letter and digit.
 */
class PasswordPolicyTest {

    private final PasswordPolicy policy = new PasswordPolicy();

    @Test
    @DisplayName("a compliant password passes validation")
    void valid() {
        assertDoesNotThrow(() -> policy.validate(RawPassword.of("Passw0rd")));
        assertDoesNotThrow(() -> policy.validate(RawPassword.of("aB3aaaaaaaaaaaaaaaaaaaaaaaaaaaaa1")));
    }

    @Test
    @DisplayName("too short / too long passwords are rejected")
    void lengthBoundaries() {
        assertViolation("Ab1");
        assertViolation("Ab1" + "x".repeat(30)); // 33 chars
    }

    @Test
    @DisplayName("passwords missing a letter or a digit are rejected")
    void missingCharacterClass() {
        assertViolation("12345678");
        assertViolation("abcdefgh");
    }

    private void assertViolation(String raw) {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> policy.validate(RawPassword.of(raw)));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.PASSWORD_POLICY_VIOLATION.getCode());
    }
}
