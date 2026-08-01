package com.novaplay.module.auth.domain.gateway;

import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import com.novaplay.module.auth.domain.model.vo.ThirdPartyUser;

/**
 * Third-party identity provider port (WeChat / QQ / GitHub / Google /
 * OpenID / OAuth2). Reserved abstraction: no OAuth SDK is connected in
 * this phase, adapters throw LOGIN_METHOD_NOT_SUPPORTED.
 */
public interface ThirdPartyLoginGateway {

    /**
     * Whether this gateway can serve the given provider.
     */
    boolean supports(ThirdPartyProvider provider);

    /**
     * Exchange the authorization code for the third-party user profile.
     */
    ThirdPartyUser fetchUser(ThirdPartyProvider provider, String authorizationCode);
}
