package com.novaplay.module.studio.domain.gateway;

public interface UserGateway {
    boolean isActive(Long userId);
    boolean isRealNameVerified(Long userId);
    String getNickname(Long userId);
}
