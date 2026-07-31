package com.novaplay.module.auth.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.assembler.AuthAssembler;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.application.dto.LoginResultDTO;
import com.novaplay.module.auth.application.dto.LoginStatusDTO;
import com.novaplay.module.auth.application.dto.OnlineSessionDTO;
import com.novaplay.module.auth.application.query.OnlineSessionQuery;
import com.novaplay.module.auth.application.service.strategy.LoginStrategy;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.event.AccountLockedEvent;
import com.novaplay.module.auth.domain.event.LoginFailedEvent;
import com.novaplay.module.auth.domain.event.LoginSucceededEvent;
import com.novaplay.module.auth.domain.gateway.LoginProtectionGateway;
import com.novaplay.module.auth.domain.gateway.SessionGateway;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Device;
import com.novaplay.module.auth.domain.model.LoginLogEntry;
import com.novaplay.module.auth.domain.model.LoginSession;
import com.novaplay.module.auth.domain.model.vo.DeviceInfo;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.IssuedToken;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.DeviceRepository;
import com.novaplay.module.auth.domain.repository.LoginLogRepository;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import com.novaplay.module.auth.domain.service.AccountLockPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Authentication use cases: login (strategy dispatch + brute-force
 * protection), logout, kick-out, renewal, status and online sessions.
 */
@Service
public class AuthApplicationService {

    private final Map<LoginMethod, LoginStrategy> strategies = new EnumMap<>(LoginMethod.class);
    private final LoginProtectionGateway loginProtectionGateway;
    private final AccountLockPolicy accountLockPolicy;
    private final SessionGateway sessionGateway;
    private final AccountRepository accountRepository;
    private final LoginSessionRepository loginSessionRepository;
    private final LoginLogRepository loginLogRepository;
    private final DeviceRepository deviceRepository;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    public AuthApplicationService(List<LoginStrategy> loginStrategies,
                                  LoginProtectionGateway loginProtectionGateway,
                                  AccountLockPolicy accountLockPolicy,
                                  SessionGateway sessionGateway,
                                  AccountRepository accountRepository,
                                  LoginSessionRepository loginSessionRepository,
                                  LoginLogRepository loginLogRepository,
                                  DeviceRepository deviceRepository,
                                  DomainEventPublisher eventPublisher,
                                  Clock clock) {
        loginStrategies.forEach(s -> strategies.put(s.method(), s));
        this.loginProtectionGateway = loginProtectionGateway;
        this.accountLockPolicy = accountLockPolicy;
        this.sessionGateway = sessionGateway;
        this.accountRepository = accountRepository;
        this.loginSessionRepository = loginSessionRepository;
        this.loginLogRepository = loginLogRepository;
        this.deviceRepository = deviceRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional
    public LoginResultDTO login(LoginCommand command) {
        LoginStrategy strategy = Optional.ofNullable(strategies.get(command.loginMethod()))
                .orElseThrow(() -> new BusinessException(AuthErrorCode.LOGIN_METHOD_NOT_SUPPORTED));
        String protectionKey = protectionKey(command);
        if (loginProtectionGateway.isLocked(protectionKey)) {
            throw new BusinessException(AuthErrorCode.ACCOUNT_LOCKED);
        }
        Account account;
        try {
            account = strategy.authenticate(command);
        } catch (BusinessException e) {
            onLoginFailure(command, protectionKey, e);
            throw e;
        }
        return onLoginSuccess(account, command, protectionKey);
    }

    public void logout() {
        Optional<String> token = sessionGateway.currentToken();
        sessionGateway.logout();
        token.ifPresent(loginSessionRepository::deactivateByToken);
    }

    /**
     * Force-logout every session of the account (admin kick-out).
     */
    public void kickoutAccount(Long accountId) {
        sessionGateway.kickoutByAccountId(accountId);
        loginSessionRepository.deactivateAllByAccountId(accountId);
    }

    /**
     * Force-logout one session by token value (kick a single device).
     */
    public void kickoutToken(String tokenValue) {
        sessionGateway.kickoutByToken(tokenValue);
        loginSessionRepository.deactivateByToken(tokenValue);
    }

    /**
     * Sliding renewal of the current token.
     */
    public void renew() {
        if (!sessionGateway.isLogin()) {
            throw new BusinessException(AuthErrorCode.TOKEN_INVALID);
        }
        sessionGateway.renew();
    }

    public LoginStatusDTO loginStatus() {
        return LoginStatusDTO.builder()
                .loggedIn(sessionGateway.isLogin())
                .accountId(sessionGateway.currentAccountId().orElse(null))
                .tokenRemainSeconds(sessionGateway.tokenRemainSeconds())
                .build();
    }

    public List<OnlineSessionDTO> listOnlineSessions(OnlineSessionQuery query) {
        return loginSessionRepository.findActiveByAccountId(query.accountId()).stream()
                .map(AuthAssembler::toOnlineSession)
                .toList();
    }

    private LoginResultDTO onLoginSuccess(Account account, LoginCommand command, String protectionKey) {
        loginProtectionGateway.resetFailures(protectionKey);
        LocalDateTime now = LocalDateTime.now(clock);
        account.recordLoginSuccess(command.loginIp(), now);
        accountRepository.update(account);

        IssuedToken token = sessionGateway.login(
                account.getId(), command.clientType(), command.deviceInfo(), command.rememberMe());
        LocalDateTime expireAt = token.timeoutSeconds() < 0 ? null : now.plusSeconds(token.timeoutSeconds());
        String deviceId = command.deviceInfo() == null ? null : command.deviceInfo().deviceId();
        loginSessionRepository.save(LoginSession.open(
                account.getId(), token.tokenValue(), deviceId, command.clientType(), command.loginIp(), expireAt));
        upsertDevice(account.getId(), command.deviceInfo(), now);
        loginLogRepository.append(LoginLogEntry.success(
                account.getId(), command.loginMethod().toLoginType(), command.loginIp(), describeDevice(command.deviceInfo())));
        eventPublisher.publish(new LoginSucceededEvent(
                account.getId(), command.loginMethod(), command.clientType(), command.loginIp(), deviceId));
        return AuthAssembler.toLoginResult(account.getId(), token);
    }

    private void onLoginFailure(LoginCommand command, String protectionKey, BusinessException cause) {
        int failures = loginProtectionGateway.recordFailure(protectionKey, accountLockPolicy.failureWindow());
        String masked = maskIdentifier(command);
        loginLogRepository.append(LoginLogEntry.failed(
                null, command.loginMethod().toLoginType(), command.loginIp(),
                describeDevice(command.deviceInfo()), cause.getMessage()));
        eventPublisher.publish(new LoginFailedEvent(
                null, masked, command.loginMethod(), command.loginIp(), cause.getMessage()));
        if (accountLockPolicy.shouldLock(failures)) {
            loginProtectionGateway.lock(protectionKey, accountLockPolicy.lockDuration());
            eventPublisher.publish(new AccountLockedEvent(
                    null, masked, failures, accountLockPolicy.lockDuration()));
        }
    }

    private void upsertDevice(Long accountId, DeviceInfo deviceInfo, LocalDateTime now) {
        if (deviceInfo == null || !deviceInfo.isPresent()) {
            return;
        }
        deviceRepository.findByAccountIdAndDeviceId(accountId, deviceInfo.deviceId())
                .ifPresentOrElse(device -> {
                    device.touch(now);
                    deviceRepository.update(device);
                }, () -> deviceRepository.save(Device.bind(accountId, deviceInfo, now)));
    }

    /**
     * Brute-force protection dimension: login method family + identifier.
     */
    private String protectionKey(LoginCommand command) {
        String identifier = command.identifier() != null
                ? command.identifier().toLowerCase()
                : String.valueOf(command.provider());
        return command.loginMethod().toLoginType().name().toLowerCase() + ":" + identifier;
    }

    private String maskIdentifier(LoginCommand command) {
        String identifier = command.identifier();
        if (identifier == null) {
            return String.valueOf(command.provider());
        }
        try {
            if (identifier.contains("@")) {
                return EmailAddress.of(identifier).masked();
            }
            return PhoneNumber.of(identifier).masked();
        } catch (RuntimeException e) {
            return identifier.length() <= 2 ? "***" : identifier.substring(0, 2) + "***";
        }
    }

    private String describeDevice(DeviceInfo deviceInfo) {
        if (deviceInfo == null || !deviceInfo.isPresent()) {
            return null;
        }
        return deviceInfo.deviceType() + "/" + deviceInfo.deviceName() + "/" + deviceInfo.deviceId();
    }
}
