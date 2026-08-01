package com.novaplay.module.game.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class TagCreatedEvent extends AbstractDomainEvent {

    private final Long gameId;
    private final Long tagId;
    private final String tagCode;

    public TagCreatedEvent(Long gameId, Long tagId, String tagCode) {
        this.gameId = gameId;
        this.tagId = tagId;
        this.tagCode = tagCode;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(tagId);
    }

    @Override
    public String getAggregateType() {
        return "GameTag";
    }
}
