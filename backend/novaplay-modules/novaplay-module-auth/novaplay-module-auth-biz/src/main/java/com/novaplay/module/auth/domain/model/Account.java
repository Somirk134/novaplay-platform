package com.novaplay.module.auth.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.enums.RegisterSource;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Identity domain aggregate root (auth_account).
 *
 * <p>Owns the account lifecycle and its credentials. Login sessions,
 * devices and logs are separate aggregates referencing the account by ID.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Account {

    private Long id;
    private PhoneNumber phone;
    private EmailAddress email;
    private AccountStatus status;
    private RegisterSource registerSource;
    private String registerIp;
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;

    @Builder.Default
    private List<Credential> credentials = new ArrayList<>();

    /**
     * Guard used before any authentication attempt.
     */
    public void assertLoginAllowed() {
        if (status == AccountStatus.BANNED) {
            throw new BusinessException(AuthErrorCode.ACCOUNT_BANNED);
        }
        if (status == AccountStatus.DEACTIVATED) {
            throw new BusinessException(AuthErrorCode.ACCOUNT_DEACTIVATED);
        }
    }

    public Optional<Credential> credentialOf(CredentialType type) {
        return credentials.stream().filter(c -> c.getType() == type).findFirst();
    }

    public Credential requirePasswordCredential() {
        return credentialOf(CredentialType.PASSWORD)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.CREDENTIAL_INVALID));
    }

    /**
     * Record a successful login stamp on the aggregate.
     */
    public void recordLoginSuccess(String loginIp, LocalDateTime at) {
        this.lastLoginAt = at;
        this.lastLoginIp = loginIp;
    }

    /**
     * Change the login password; the new hash must already pass the
     * password policy and hashing in the caller.
     */
    public void changePassword(String newPasswordHash) {
        requirePasswordCredential().rotateHash(newPasswordHash);
    }

    public void ban() {
        this.status = AccountStatus.BANNED;
    }

    public void deactivate() {
        this.status = AccountStatus.DEACTIVATED;
    }

    public void attachCredential(Credential credential) {
        this.credentials.add(credential);
    }
}
