package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.game.api.GameApi;
import com.novaplay.module.game.api.dto.GameDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameCatalogGatewayImpl implements GameCatalogGateway {

    private final GameApi gameApi;

    @Override
    public boolean isGameEnabled(Long gameId) {
        return gameApi.isEnabled(gameId);
    }

    @Override
    public String getGameName(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getGameName).orElse(null);
    }

    @Override
    public String getGameCode(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getGameCode).orElse(null);
    }
}
