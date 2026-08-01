package com.novaplay.module.auth.application.command;

import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import com.novaplay.module.auth.domain.model.vo.DeviceInfo;

/**
 * Unified login use-case input, dispatched to a {@code LoginStrategy}
 * by {@link #loginMethod()}.
 *
 * @param identifier        phone / email / username depending on method
 * @param password          raw password for password methods
 * @param verifyCode        SMS/email code for code methods
 * @param provider          third-party provider for THIRD_PARTY
 * @param authorizationCode third-party authorization code
 */
public record LoginCommand(
        LoginMethod loginMethod,
        String identifier,
        String password,
        String verifyCode,
        ThirdPartyProvider provider,
        String authorizationCode,
        ClientType clientType,
        DeviceInfo deviceInfo,
        boolean rememberMe,
        String loginIp) {
}
