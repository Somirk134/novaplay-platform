package com.novaplay.module.studio.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class StudioCreatedEvent extends AbstractDomainEvent {

    private final Long studioId;
    private final Long ownerId;

    public StudioCreatedEvent(Long studioId, Long ownerId) {
        this.studioId = studioId;
        this.ownerId = ownerId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(studioId);
    }

    @Override
    public String getAggregateType() {
        return "Studio";
    }
}
