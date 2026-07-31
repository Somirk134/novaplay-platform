package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Phone + SMS code login. The code is validated against the Redis copy
 * written by the verify-code use case and consumed on success (one-shot).
 *
 * <p>Auto-registration on unknown phone is reserved for the user-domain
 * phase; unknown accounts fail with ACCOUNT_NOT_FOUND.
 */
@Component
@RequiredArgsConstructor
public class SmsCodeLoginStrategy implements LoginStrategy {

    private final AccountRepository accountRepository;
    private final CacheService cacheService;

    @Override
    public LoginMethod method() {
        return LoginMethod.SMS_CODE;
    }

    @Override
    public Account authenticate(LoginCommand command) {
        PhoneNumber phone = PhoneNumber.of(command.identifier());
        String key = AuthCacheKeys.verifyCode(VerifyCodeBizType.LOGIN, phone.value());
        String cached = cacheService.get(key, String.class)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.VERIFY_CODE_INVALID));
        if (command.verifyCode() == null || !cached.equals(command.verifyCode())) {
            throw new BusinessException(AuthErrorCode.VERIFY_CODE_INVALID);
        }
        Account account = accountRepository.findByPhone(phone)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.ACCOUNT_NOT_FOUND));
        account.assertLoginAllowed();
        cacheService.delete(key);
        return account;
    }
}
