package com.novaplay.module.user.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.vo.SecurityPassword;

import java.util.regex.Pattern;

/**
 * Pay/withdraw password policy: exactly six numeric digits (003 §5.2.5
 * BCrypt storage; format aligned with common payment PIN practice).
 */
public class SecurityPasswordPolicy {

    private static final Pattern SIX_DIGITS = Pattern.compile("^\\d{6}$");

    public void validate(SecurityPassword password) {
        if (!SIX_DIGITS.matcher(password.value()).matches()) {
            throw new BusinessException(UserErrorCode.SECURITY_PASSWORD_INVALID);
        }
    }
}
