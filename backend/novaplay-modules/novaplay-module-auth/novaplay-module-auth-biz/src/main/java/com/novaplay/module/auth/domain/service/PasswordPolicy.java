package com.novaplay.module.auth.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.model.vo.RawPassword;

import java.util.regex.Pattern;

/**
 * Password complexity policy: 8-32 characters, must contain at least one
 * letter and one digit.
 */
public class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 32;

    private static final Pattern HAS_LETTER = Pattern.compile("[A-Za-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("\\d");

    /**
     * Validate the raw password, throwing PASSWORD_POLICY_VIOLATION on
     * any rule breach.
     */
    public void validate(RawPassword rawPassword) {
        String value = rawPassword.value();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new BusinessException(AuthErrorCode.PASSWORD_POLICY_VIOLATION);
        }
        if (!HAS_LETTER.matcher(value).find() || !HAS_DIGIT.matcher(value).find()) {
            throw new BusinessException(AuthErrorCode.PASSWORD_POLICY_VIOLATION);
        }
    }
}
