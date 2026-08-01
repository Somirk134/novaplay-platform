package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.auth.api.AuthAccountApi;
import com.novaplay.module.user.domain.gateway.AccountGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter to the identity domain: translates the
 * {@link AccountGateway} port onto the published {@link AuthAccountApi}
 * so the user domain never touches identity internals.
 */
@Component
@RequiredArgsConstructor
public class AuthAccountGatewayImpl implements AccountGateway {

    private final AuthAccountApi authAccountApi;

    @Override
    public boolean isLoginAllowed(Long accountId) {
        return authAccountApi.isLoginAllowed(accountId);
    }

    @Override
    public void kickout(Long accountId) {
        authAccountApi.kickout(accountId);
    }
}
