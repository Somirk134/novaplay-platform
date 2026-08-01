package com.novaplay.module.auth.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Credential;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Authentication domain service: status guard + credential verification.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationDomainServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 7, 31, 9, 0);

    @Mock
    private PasswordHasher passwordHasher;

    private AuthenticationDomainService service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationDomainService(passwordHasher);
    }

    private Account account(AccountStatus status) {
        Credential credential = Credential.builder()
                .accountId(1L).type(CredentialType.PASSWORD).passwordHash("stored-hash").build();
        return Account.builder()
                .id(1L).status(status)
                .credentials(new ArrayList<>(List.of(credential)))
                .build();
    }

    @Test
    @DisplayName("authenticateWithPassword succeeds when the hash matches")
    void authenticate_success() {
        when(passwordHasher.matches(any(RawPassword.class), eq("stored-hash"))).thenReturn(true);
        assertDoesNotThrow(() -> service.authenticateWithPassword(
                account(AccountStatus.NORMAL), RawPassword.of("Passw0rd"), NOW));
    }

    @Test
    @DisplayName("authenticateWithPassword throws CREDENTIAL_INVALID on hash mismatch")
    void authenticate_wrongPassword() {
        when(passwordHasher.matches(any(RawPassword.class), eq("stored-hash"))).thenReturn(false);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.authenticateWithPassword(
                account(AccountStatus.NORMAL), RawPassword.of("Passw0rd"), NOW));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.CREDENTIAL_INVALID.getCode());
    }

    @Test
    @DisplayName("authenticateWithPassword rejects a banned account before comparing the hash")
    void authenticate_banned() {
        BusinessException ex = assertThrows(BusinessException.class, () -> service.authenticateWithPassword(
                account(AccountStatus.BANNED), RawPassword.of("Passw0rd"), NOW));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.ACCOUNT_BANNED.getCode());
    }

    @Test
    @DisplayName("verifyCurrentPassword throws OLD_PASSWORD_MISMATCH when the old password is wrong")
    void verifyCurrentPassword_mismatch() {
        when(passwordHasher.matches(any(RawPassword.class), eq("stored-hash"))).thenReturn(false);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.verifyCurrentPassword(
                account(AccountStatus.NORMAL), RawPassword.of("WrongOld1")));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.OLD_PASSWORD_MISMATCH.getCode());
    }
}
