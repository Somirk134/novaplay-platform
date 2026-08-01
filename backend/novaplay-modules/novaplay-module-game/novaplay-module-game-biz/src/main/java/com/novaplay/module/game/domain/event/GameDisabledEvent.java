package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class GameDisabledEvent extends AbstractDomainEvent {

    private final Long gameId;

    public GameDisabledEvent(Long gameId) {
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
