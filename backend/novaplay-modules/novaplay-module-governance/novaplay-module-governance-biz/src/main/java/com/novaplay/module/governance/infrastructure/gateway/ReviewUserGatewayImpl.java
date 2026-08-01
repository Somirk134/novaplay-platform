package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.UserGateway;
import com.novaplay.module.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("governanceUserGateway")
@Profile("!standalone")
@RequiredArgsConstructor
public class ReviewUserGatewayImpl implements UserGateway {

    private final UserApi userApi;

    @Override
    public boolean isActive(Long userId) {
        return userApi.isActive(userId);
    }
}
