package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class AreaCreatedEvent extends AbstractDomainEvent {

    private final Long gameId;
    private final Long areaId;
    private final String areaCode;

    public AreaCreatedEvent(Long gameId, Long areaId, String areaCode) {
        this.gameId = gameId;
        this.areaId = areaId;
        this.areaCode = areaCode;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(areaId);
    }

    @Override
    public String getAggregateType() {
        return "GameArea";
    }
}
