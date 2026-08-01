package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.game.api.GameApi;
import com.novaplay.module.game.api.dto.GameDTO;
import com.novaplay.module.order.domain.gateway.GameGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("orderGameGateway")
@RequiredArgsConstructor
public class OrderGameGatewayImpl implements GameGateway {

    private final GameApi gameApi;

    @Override
    public boolean isEnabled(Long gameId) {
        return gameApi.isEnabled(gameId);
    }

    @Override
    public String getGameCode(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getGameCode).orElse(null);
    }

    @Override
    public String getGameName(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getGameName).orElse(null);
    }

    @Override
    public String getIconUrl(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getIconUrl).orElse(null);
    }
}
