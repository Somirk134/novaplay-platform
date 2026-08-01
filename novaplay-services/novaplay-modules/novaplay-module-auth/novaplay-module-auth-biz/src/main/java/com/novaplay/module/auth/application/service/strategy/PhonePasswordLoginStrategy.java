package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.service.AuthenticationDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Phone + password login.
 */
@Component
@RequiredArgsConstructor
public class PhonePasswordLoginStrategy implements LoginStrategy {

    private final AccountRepository accountRepository;
    private final AuthenticationDomainService authenticationDomainService;
    private final Clock clock;

    @Override
    public LoginMethod method() {
        return LoginMethod.PHONE_PASSWORD;
    }

    @Override
    public Account authenticate(LoginCommand command) {
        PhoneNumber phone = PhoneNumber.of(command.identifier());
        Account account = accountRepository.findByPhone(phone)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.CREDENTIAL_INVALID));
        authenticationDomainService.authenticateWithPassword(
                account, RawPassword.of(command.password()), LocalDateTime.now(clock));
        return account;
    }
}
