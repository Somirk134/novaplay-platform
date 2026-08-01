package com.novaplay.module.auth.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Credential entity inside the Account aggregate (auth_credential).
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Credential {

    private Long id;
    private Long accountId;
    private CredentialType type;
    private String passwordHash;
    /** Extra salt column reserved by 003; BCrypt embeds its own salt. */
    private String salt;
    private LocalDateTime expireAt;

    public boolean isExpired(LocalDateTime now) {
        return expireAt != null && expireAt.isBefore(now);
    }

    public void assertUsable(LocalDateTime now) {
        if (isExpired(now)) {
            throw new BusinessException(AuthErrorCode.CREDENTIAL_EXPIRED);
        }
    }

    /**
     * Rotate the password hash after a change/reset.
     */
    public void rotateHash(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.expireAt = null;
    }
}
