package com.novaplay.module.auth.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.ChangePasswordCommand;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.event.PasswordChangedEvent;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.gateway.SessionGateway;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Credential;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import com.novaplay.module.auth.domain.service.AuthenticationDomainService;
import com.novaplay.module.auth.domain.service.PasswordPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Password change use case: verify old password, enforce policy, rotate
 * the hash and force re-login on all sessions.
 */
@ExtendWith(MockitoExtension.class)
class PasswordApplicationServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private AuthenticationDomainService authenticationDomainService;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private SessionGateway sessionGateway;
    @Mock
    private LoginSessionRepository loginSessionRepository;
    @Mock
    private CacheService cacheService;
    @Mock
    private DomainEventPublisher eventPublisher;

    private final PasswordPolicy passwordPolicy = new PasswordPolicy();

    private PasswordApplicationService service;

    @BeforeEach
    void setUp() {
        service = new PasswordApplicationService(accountRepository, authenticationDomainService,
                passwordPolicy, passwordHasher, sessionGateway, loginSessionRepository,
                cacheService, eventPublisher);
    }

    @Test
    @DisplayName("changePassword rotates the hash, updates the account and forces re-login")
    void changePassword_success() {
        Credential credential = Credential.builder()
                .accountId(1L).type(CredentialType.PASSWORD).passwordHash("old-hash").build();
        Account account = Account.builder().id(1L).status(AccountStatus.NORMAL)
                .credentials(new ArrayList<>(List.of(credential))).build();
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(passwordHasher.hash(any(RawPassword.class))).thenReturn("new-hash");

        service.changePassword(new ChangePasswordCommand(1L, "OldPass123", "NewPass123"));

        assertThat(account.requirePasswordCredential().getPasswordHash()).isEqualTo("new-hash");
        verify(authenticationDomainService).verifyCurrentPassword(any(Account.class), any(RawPassword.class));
        verify(accountRepository).update(account);
        verify(sessionGateway).kickoutByAccountId(1L);
        verify(loginSessionRepository).deactivateAllByAccountId(1L);
        verify(eventPublisher).publish(any(PasswordChangedEvent.class));
    }

    @Test
    @DisplayName("changePassword on a missing account throws ACCOUNT_NOT_FOUND")
    void changePassword_accountNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.changePassword(new ChangePasswordCommand(99L, "OldPass123", "NewPass123")));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.ACCOUNT_NOT_FOUND.getCode());
    }
}
