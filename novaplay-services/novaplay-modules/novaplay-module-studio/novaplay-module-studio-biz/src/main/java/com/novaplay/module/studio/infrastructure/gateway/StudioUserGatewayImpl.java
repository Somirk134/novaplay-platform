package com.novaplay.module.studio.infrastructure.gateway;

import com.novaplay.module.studio.domain.gateway.UserGateway;
import com.novaplay.module.user.api.UserApi;
import com.novaplay.module.user.api.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("studioUserGateway")
@RequiredArgsConstructor
public class StudioUserGatewayImpl implements UserGateway {

    private final UserApi userApi;

    @Override
    public boolean isActive(Long userId) {
        return userApi.isActive(userId);
    }

    @Override
    public boolean isRealNameVerified(Long userId) {
        return userApi.getUser(userId).map(UserDTO::isRealNamed).orElse(false);
    }

    @Override
    public String getNickname(Long userId) {
        return userApi.getUser(userId).map(UserDTO::getNickname).orElse(null);
    }
}
