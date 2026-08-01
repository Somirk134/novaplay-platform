package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.model.Account;

/**
 * Login strategy: resolves and authenticates the account for one
 * {@link LoginMethod}. Implementations throw domain BusinessExceptions
 * on any failure; the caller owns brute-force protection, session
 * issuing, logging and events.
 */
public interface LoginStrategy {

    LoginMethod method();

    Account authenticate(LoginCommand command);
}
