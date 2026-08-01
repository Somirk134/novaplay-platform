package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.UserGateway;
import com.novaplay.module.user.api.UserApi;
import com.novaplay.module.user.api.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("orderUserGateway")
@RequiredArgsConstructor
public class OrderUserGatewayImpl implements UserGateway {

    private final UserApi userApi;

    @Override
    public boolean isActive(Long userId) {
        return userApi.isActive(userId);
    }

    @Override
    public String getNickname(Long userId) {
        return userApi.getUser(userId).map(UserDTO::getNickname).orElse(null);
    }

    @Override
    public String getUserNo(Long userId) {
        return userApi.getUser(userId).map(UserDTO::getUserNo).orElse(null);
    }

    @Override
    public String getAvatarUrl(Long userId) {
        return userApi.getUser(userId).map(UserDTO::getAvatarUrl).orElse(null);
    }
}
