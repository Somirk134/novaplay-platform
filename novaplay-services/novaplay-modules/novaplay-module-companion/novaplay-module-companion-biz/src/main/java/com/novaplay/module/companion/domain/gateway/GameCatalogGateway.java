package com.novaplay.module.companion.domain.gateway;

public interface GameCatalogGateway {
    boolean isGameEnabled(Long gameId);
    String getGameName(Long gameId);
    String getGameCode(Long gameId);
}
