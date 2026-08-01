package com.novaplay.module.order.domain.gateway;

public interface GameGateway {

    boolean isEnabled(Long gameId);

    String getGameCode(Long gameId);

    String getGameName(Long gameId);

    String getIconUrl(Long gameId);
}
