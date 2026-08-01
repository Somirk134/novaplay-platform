package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class GameCreatedEvent extends AbstractDomainEvent {

    private final Long gameId;
    private final String gameCode;
    private final String gameName;

    public GameCreatedEvent(Long gameId, String gameCode, String gameName) {
        this.gameId = gameId;
        this.gameCode = gameCode;
        this.gameName = gameName;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(gameId);
    }

    @Override
    public String getAggregateType() {
        return "Game";
    }
}
