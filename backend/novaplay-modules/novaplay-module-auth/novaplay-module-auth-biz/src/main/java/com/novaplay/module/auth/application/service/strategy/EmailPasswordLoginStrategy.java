package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.service.AuthenticationDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Email + password login.
 */
@Component
@RequiredArgsConstructor
public class EmailPasswordLoginStrategy implements LoginStrategy {

    private final AccountRepository accountRepository;
    private final AuthenticationDomainService authenticationDomainService;
    private final Clock clock;

    @Override
    public LoginMethod method() {
        return LoginMethod.EMAIL_PASSWORD;
    }

    @Override
    public Account authenticate(LoginCommand command) {
        EmailAddress email = EmailAddress.of(command.identifier());
        Account account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.CREDENTIAL_INVALID));
        authenticationDomainService.authenticateWithPassword(
                account, RawPassword.of(command.password()), LocalDateTime.now(clock));
        return account;
    }
}
