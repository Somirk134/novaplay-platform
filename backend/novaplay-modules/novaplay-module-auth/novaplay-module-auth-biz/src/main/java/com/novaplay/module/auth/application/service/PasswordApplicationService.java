package com.novaplay.module.auth.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.ChangePasswordCommand;
import com.novaplay.module.auth.application.command.ResetPasswordCommand;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.enums.ReceiverType;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.event.PasswordChangedEvent;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.gateway.SessionGateway;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Credential;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import com.novaplay.module.auth.domain.service.AuthenticationDomainService;
import com.novaplay.module.auth.domain.service.PasswordPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Password use cases: self-service change and forgot-password reset.
 *
 * <p>Password history checks are a reserved capability: no history
 * table exists in 003 (reported as a DB gap), so only the current hash
 * is compared.
 */
@Service
@RequiredArgsConstructor
public class PasswordApplicationService {

    private final AccountRepository accountRepository;
    private final AuthenticationDomainService authenticationDomainService;
    private final PasswordPolicy passwordPolicy;
    private final PasswordHasher passwordHasher;
    private final SessionGateway sessionGateway;
    private final LoginSessionRepository loginSessionRepository;
    private final CacheService cacheService;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    public void changePassword(ChangePasswordCommand command) {
        Account account = accountRepository.findById(command.accountId())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.ACCOUNT_NOT_FOUND));
        authenticationDomainService.verifyCurrentPassword(account, RawPassword.of(command.oldPassword()));
        RawPassword newPassword = RawPassword.of(command.newPassword());
        passwordPolicy.validate(newPassword);
        account.changePassword(passwordHasher.hash(newPassword));
        accountRepository.update(account);
        forceRelogin(account.getId());
        eventPublisher.publish(new PasswordChangedEvent(
                account.getId(), CredentialType.PASSWORD, PasswordChangedEvent.ChangeKind.CHANGE));
    }

    @Transactional
    public void resetPassword(ResetPasswordCommand command) {
        String receiver = normalizeReceiver(command.receiver(), command.receiverType());
        String codeKey = AuthCacheKeys.verifyCode(VerifyCodeBizType.RESET, receiver);
        String cached = cacheService.get(codeKey, String.class)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.VERIFY_CODE_INVALID));
        if (command.verifyCode() == null || !cached.equals(command.verifyCode())) {
            throw new BusinessException(AuthErrorCode.VERIFY_CODE_INVALID);
        }
        Account account = findByReceiver(receiver, command.receiverType());
        RawPassword newPassword = RawPassword.of(command.newPassword());
        passwordPolicy.validate(newPassword);
        String newHash = passwordHasher.hash(newPassword);
        account.credentialOf(CredentialType.PASSWORD).ifPresentOrElse(
                credential -> account.changePassword(newHash),
                () -> account.attachCredential(Credential.builder()
                        .accountId(account.getId())
                        .type(CredentialType.PASSWORD)
                        .passwordHash(newHash)
                        .build()));
        accountRepository.update(account);
        cacheService.delete(codeKey);
        forceRelogin(account.getId());
        eventPublisher.publish(new PasswordChangedEvent(
                account.getId(), CredentialType.PASSWORD, PasswordChangedEvent.ChangeKind.RESET));
    }

    /**
     * Every session dies after a password change/reset.
     */
    private void forceRelogin(Long accountId) {
        sessionGateway.kickoutByAccountId(accountId);
        loginSessionRepository.deactivateAllByAccountId(accountId);
    }

    private String normalizeReceiver(String receiver, ReceiverType receiverType) {
        return receiverType == ReceiverType.PHONE
                ? PhoneNumber.of(receiver).value()
                : EmailAddress.of(receiver).value();
    }

    private Account findByReceiver(String receiver, ReceiverType receiverType) {
        return (receiverType == ReceiverType.PHONE
                ? accountRepository.findByPhone(PhoneNumber.of(receiver))
                : accountRepository.findByEmail(EmailAddress.of(receiver)))
                .orElseThrow(() -> new BusinessException(AuthErrorCode.ACCOUNT_NOT_FOUND));
    }
}
