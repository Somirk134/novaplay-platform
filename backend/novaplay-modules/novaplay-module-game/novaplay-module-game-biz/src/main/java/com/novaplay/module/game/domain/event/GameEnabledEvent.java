package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class GameEnabledEvent extends AbstractDomainEvent {

    private final Long gameId;

    public GameEnabledEvent(Long gameId) {
        this.gameId = gameId;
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
