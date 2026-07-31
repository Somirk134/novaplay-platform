package com.novaplay.module.auth.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Credential;
import com.novaplay.module.auth.domain.model.vo.RawPassword;

import java.time.LocalDateTime;

/**
 * Authentication domain service orchestrating account status guards and
 * credential verification. Pure domain logic - the only collaborator is
 * the {@link PasswordHasher} port.
 */
public class AuthenticationDomainService {

    private final PasswordHasher passwordHasher;

    public AuthenticationDomainService(PasswordHasher passwordHasher) {
        this.passwordHasher = passwordHasher;
    }

    /**
     * Full password authentication: status guard, credential usability,
     * then hash comparison. Throws CREDENTIAL_INVALID on mismatch.
     */
    public void authenticateWithPassword(Account account, RawPassword rawPassword, LocalDateTime now) {
        account.assertLoginAllowed();
        Credential credential = account.requirePasswordCredential();
        credential.assertUsable(now);
        if (!passwordHasher.matches(rawPassword, credential.getPasswordHash())) {
            throw new BusinessException(AuthErrorCode.CREDENTIAL_INVALID);
        }
    }

    /**
     * Verify the current password of a logged-in account (change-password
     * flow). Throws OLD_PASSWORD_MISMATCH on mismatch.
     */
    public void verifyCurrentPassword(Account account, RawPassword oldPassword) {
        Credential credential = account.requirePasswordCredential();
        if (!passwordHasher.matches(oldPassword, credential.getPasswordHash())) {
            throw new BusinessException(AuthErrorCode.OLD_PASSWORD_MISMATCH);
        }
    }
}
