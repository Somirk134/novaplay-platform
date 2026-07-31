package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.model.Account;
import org.springframework.stereotype.Component;

/**
 * Username + password login - reserved abstraction.
 *
 * <p>auth_account (003 §5.1.1) has no username column, so this method
 * cannot be persisted; it fails fast with LOGIN_METHOD_NOT_SUPPORTED
 * until the database design adds the column (reported as a DB gap).
 */
@Component
public class UsernamePasswordLoginStrategy implements LoginStrategy {

    @Override
    public LoginMethod method() {
        return LoginMethod.USERNAME_PASSWORD;
    }

    @Override
    public Account authenticate(LoginCommand command) {
        throw new BusinessException(AuthErrorCode.LOGIN_METHOD_NOT_SUPPORTED);
    }
}
