package com.novaplay.module.user.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.gateway.SecurityPasswordHasher;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.model.vo.SecurityPassword;

/**
 * Security password verification against stored BCrypt hashes.
 */
public class SecurityDomainService {

    private final SecurityPasswordHasher passwordHasher;

    public SecurityDomainService(SecurityPasswordHasher passwordHasher) {
        this.passwordHasher = passwordHasher;
    }

    public void verifyPayPassword(UserSecuritySetting setting, SecurityPassword password) {
        if (!setting.isPayPasswordSet()) {
            throw new BusinessException(UserErrorCode.PAY_PASSWORD_NOT_SET);
        }
        if (!passwordHasher.matches(password, setting.getPayPasswordHash())) {
            throw new BusinessException(UserErrorCode.PAY_PASSWORD_MISMATCH);
        }
    }

    public void verifyWithdrawPassword(UserSecuritySetting setting, SecurityPassword password) {
        if (!setting.isWithdrawPasswordSet()) {
            throw new BusinessException(UserErrorCode.WITHDRAW_PASSWORD_NOT_SET);
        }
        if (!passwordHasher.matches(password, setting.getWithdrawPasswordHash())) {
            throw new BusinessException(UserErrorCode.WITHDRAW_PASSWORD_MISMATCH);
        }
    }
}
