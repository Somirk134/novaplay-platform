package com.novaplay.module.order.domain.gateway;

public interface UserGateway {

    boolean isActive(Long userId);

    String getNickname(Long userId);

    String getUserNo(Long userId);

    String getAvatarUrl(Long userId);
}
