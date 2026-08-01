package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class HeroCreatedEvent extends AbstractDomainEvent {

    private final Long gameId;
    private final Long heroId;
    private final String heroCode;

    public HeroCreatedEvent(Long gameId, Long heroId, String heroCode) {
        this.gameId = gameId;
        this.heroId = heroId;
        this.heroCode = heroCode;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(heroId);
    }

    @Override
    public String getAggregateType() {
        return "GameHero";
    }
}
