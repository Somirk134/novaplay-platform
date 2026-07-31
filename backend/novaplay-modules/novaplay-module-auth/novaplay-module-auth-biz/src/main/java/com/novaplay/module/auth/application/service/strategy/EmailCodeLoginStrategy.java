package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Email + code login, mirroring {@link SmsCodeLoginStrategy} on the
 * email channel.
 */
@Component
@RequiredArgsConstructor
public class EmailCodeLoginStrategy implements LoginStrategy {

    private final AccountRepository accountRepository;
    private final CacheService cacheService;

    @Override
    public LoginMethod method() {
        return LoginMethod.EMAIL_CODE;
    }

    @Override
    public Account authenticate(LoginCommand command) {
        EmailAddress email = EmailAddress.of(command.identifier());
        String key = AuthCacheKeys.verifyCode(VerifyCodeBizType.LOGIN, email.value());
        String cached = cacheService.get(key, String.class)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.VERIFY_CODE_INVALID));
        if (command.verifyCode() == null || !cached.equals(command.verifyCode())) {
            throw new BusinessException(AuthErrorCode.VERIFY_CODE_INVALID);
        }
        Account account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.ACCOUNT_NOT_FOUND));
        account.assertLoginAllowed();
        cacheService.delete(key);
        return account;
    }
}
