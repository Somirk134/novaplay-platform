package com.novaplay.module.auth.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.application.dto.LoginResultDTO;
import com.novaplay.module.auth.application.service.strategy.LoginStrategy;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.event.AccountLockedEvent;
import com.novaplay.module.auth.domain.event.LoginSucceededEvent;
import com.novaplay.module.auth.domain.gateway.LoginProtectionGateway;
import com.novaplay.module.auth.domain.gateway.SessionGateway;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.LoginSession;
import com.novaplay.module.auth.domain.model.vo.DeviceInfo;
import com.novaplay.module.auth.domain.model.vo.IssuedToken;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.DeviceRepository;
import com.novaplay.module.auth.domain.repository.LoginLogRepository;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import com.novaplay.module.auth.domain.service.AccountLockPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Authentication application service: login dispatch, brute-force
 * protection and the success/failure/lock branches.
 */
@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-07-31T00:00:00Z"), ZoneId.of("UTC"));

    @Mock
    private LoginStrategy phonePasswordStrategy;
    @Mock
    private LoginProtectionGateway loginProtectionGateway;
    @Mock
    private SessionGateway sessionGateway;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private LoginSessionRepository loginSessionRepository;
    @Mock
    private LoginLogRepository loginLogRepository;
    @Mock
    private DeviceRepository deviceRepository;
    @Mock
    private DomainEventPublisher eventPublisher;

    private final AccountLockPolicy accountLockPolicy = new AccountLockPolicy();

    private AuthApplicationService service;

    @BeforeEach
    void setUp() {
        service = new AuthApplicationService(
                List.of(phonePasswordStrategy), loginProtectionGateway, accountLockPolicy,
                sessionGateway, accountRepository, loginSessionRepository, loginLogRepository,
                deviceRepository, eventPublisher, clock);
    }

    private LoginCommand phoneLogin() {
        return new LoginCommand(LoginMethod.PHONE_PASSWORD, "13800138000", "Passw0rd",
                null, null, null, ClientType.WEB, new DeviceInfo("d1", "Chrome", "WEB"), false, "203.0.113.9");
    }

    @Test
    @DisplayName("login success issues a token, persists the session and publishes LoginSucceededEvent")
    void login_success() {
        Account account = Account.builder().id(42L).status(AccountStatus.NORMAL).build();
        when(phonePasswordStrategy.method()).thenReturn(LoginMethod.PHONE_PASSWORD);
        when(loginProtectionGateway.isLocked(anyString())).thenReturn(false);
        when(phonePasswordStrategy.authenticate(any())).thenReturn(account);
        when(sessionGateway.login(anyLong(), any(), any(), anyBoolean()))
                .thenReturn(new IssuedToken("tok-abc", 7200));
        when(deviceRepository.findByAccountIdAndDeviceId(anyLong(), anyString())).thenReturn(Optional.empty());

        LoginResultDTO result = service.login(phoneLogin());

        assertThat(result.getAccountId()).isEqualTo(42L);
        assertThat(result.getTokenValue()).isEqualTo("tok-abc");
        verify(loginProtectionGateway).resetFailures(anyString());
        verify(accountRepository).update(account);
        verify(loginSessionRepository).save(any(LoginSession.class));
        verify(loginLogRepository).append(any());
        verify(eventPublisher).publish(any(LoginSucceededEvent.class));
    }

    @Test
    @DisplayName("login on a locked identifier fails fast with ACCOUNT_LOCKED and never authenticates")
    void login_locked() {
        when(phonePasswordStrategy.method()).thenReturn(LoginMethod.PHONE_PASSWORD);
        when(loginProtectionGateway.isLocked(anyString())).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.login(phoneLogin()));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.ACCOUNT_LOCKED.getCode());
        verify(phonePasswordStrategy, never()).authenticate(any());
    }

    @Test
    @DisplayName("login with an unregistered method throws LOGIN_METHOD_NOT_SUPPORTED")
    void login_methodNotSupported() {
        when(phonePasswordStrategy.method()).thenReturn(LoginMethod.PHONE_PASSWORD);
        LoginCommand smsCommand = new LoginCommand(LoginMethod.SMS_CODE, "13800138000", null,
                "123456", null, null, ClientType.APP, null, false, "203.0.113.9");

        BusinessException ex = assertThrows(BusinessException.class, () -> service.login(smsCommand));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.LOGIN_METHOD_NOT_SUPPORTED.getCode());
    }

    @Test
    @DisplayName("reaching the failure threshold locks the identifier and publishes AccountLockedEvent")
    void login_failureTriggersLock() {
        when(phonePasswordStrategy.method()).thenReturn(LoginMethod.PHONE_PASSWORD);
        when(loginProtectionGateway.isLocked(anyString())).thenReturn(false);
        when(phonePasswordStrategy.authenticate(any()))
                .thenThrow(new BusinessException(AuthErrorCode.CREDENTIAL_INVALID));
        when(loginProtectionGateway.recordFailure(anyString(), any())).thenReturn(5);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.login(phoneLogin()));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.CREDENTIAL_INVALID.getCode());
        verify(loginProtectionGateway).lock(anyString(), any());
        verify(eventPublisher).publish(any(AccountLockedEvent.class));
    }

    @Test
    @DisplayName("renew throws TOKEN_INVALID when there is no active session")
    void renew_notLoggedIn() {
        when(sessionGateway.isLogin()).thenReturn(false);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.renew());
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.TOKEN_INVALID.getCode());
        verify(sessionGateway, never()).renew();
    }
}
