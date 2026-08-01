package com.novaplay.module.companion.domain.gateway;

public interface UserGateway {
    boolean isActive(Long userId);
    boolean isRealNameVerified(Long userId);
    String getNickname(Long userId);
}
