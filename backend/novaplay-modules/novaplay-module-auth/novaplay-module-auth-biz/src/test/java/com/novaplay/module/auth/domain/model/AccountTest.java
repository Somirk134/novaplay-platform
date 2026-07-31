package com.novaplay.module.auth.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Account aggregate lifecycle and credential guard behaviour.
 */
class AccountTest {

    private Account normalAccountWithPassword() {
        Credential credential = Credential.builder()
                .accountId(1L)
                .type(CredentialType.PASSWORD)
                .passwordHash("old-hash")
                .build();
        return Account.builder()
                .id(1L)
                .status(AccountStatus.NORMAL)
                .credentials(new ArrayList<>(List.of(credential)))
                .build();
    }

    @Test
    @DisplayName("assertLoginAllowed passes for a normal account")
    void assertLoginAllowed_normal() {
        assertDoesNotThrow(() -> normalAccountWithPassword().assertLoginAllowed());
    }

    @Test
    @DisplayName("assertLoginAllowed rejects banned and deactivated accounts with dedicated codes")
    void assertLoginAllowed_blocked() {
        Account banned = normalAccountWithPassword();
        banned.ban();
        BusinessException bannedEx = assertThrows(BusinessException.class, banned::assertLoginAllowed);
        assertThat(bannedEx.getCode()).isEqualTo(AuthErrorCode.ACCOUNT_BANNED.getCode());

        Account deactivated = normalAccountWithPassword();
        deactivated.deactivate();
        BusinessException deactivatedEx = assertThrows(BusinessException.class, deactivated::assertLoginAllowed);
        assertThat(deactivatedEx.getCode()).isEqualTo(AuthErrorCode.ACCOUNT_DEACTIVATED.getCode());
    }

    @Test
    @DisplayName("requirePasswordCredential returns the PASSWORD credential or fails with CREDENTIAL_INVALID")
    void requirePasswordCredential() {
        Account account = normalAccountWithPassword();
        assertThat(account.requirePasswordCredential().getType()).isEqualTo(CredentialType.PASSWORD);

        Account noCredential = Account.builder().id(2L).status(AccountStatus.NORMAL).build();
        BusinessException ex = assertThrows(BusinessException.class, noCredential::requirePasswordCredential);
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.CREDENTIAL_INVALID.getCode());
    }

    @Test
    @DisplayName("recordLoginSuccess stamps the last login time and ip")
    void recordLoginSuccess() {
        Account account = normalAccountWithPassword();
        LocalDateTime at = LocalDateTime.of(2026, 7, 31, 10, 0);
        account.recordLoginSuccess("203.0.113.1", at);
        assertThat(account.getLastLoginAt()).isEqualTo(at);
        assertThat(account.getLastLoginIp()).isEqualTo("203.0.113.1");
    }

    @Test
    @DisplayName("changePassword rotates the PASSWORD credential hash and clears expiry")
    void changePassword() {
        Account account = normalAccountWithPassword();
        account.changePassword("new-hash");
        assertThat(account.requirePasswordCredential().getPasswordHash()).isEqualTo("new-hash");
        assertThat(account.requirePasswordCredential().getExpireAt()).isNull();
    }

    @Test
    @DisplayName("attachCredential adds a credential to the aggregate")
    void attachCredential() {
        Account account = Account.builder().id(3L).status(AccountStatus.NORMAL).build();
        account.attachCredential(Credential.builder()
                .accountId(3L).type(CredentialType.PASSWORD).passwordHash("h").build());
        assertThat(account.credentialOf(CredentialType.PASSWORD)).isPresent();
    }
}
