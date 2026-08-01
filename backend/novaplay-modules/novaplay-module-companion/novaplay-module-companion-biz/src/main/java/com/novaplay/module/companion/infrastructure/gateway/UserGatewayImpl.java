package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.user.api.UserApi;
import com.novaplay.module.user.api.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserGatewayImpl implements UserGateway {

    private final UserApi userApi;

    @Override
    public boolean isActive(Long userId) {
        return userApi.isActive(userId);
    }

    @Override
    public boolean isRealNameVerified(Long userId) {
        return userApi.getUser(userId)
                .map(UserDTO::isRealNamed)
                .orElse(false);
    }

    @Override
    public String getNickname(Long userId) {
        return userApi.getUser(userId).map(u -> u.getNickname()).orElse(null);
    }
}
