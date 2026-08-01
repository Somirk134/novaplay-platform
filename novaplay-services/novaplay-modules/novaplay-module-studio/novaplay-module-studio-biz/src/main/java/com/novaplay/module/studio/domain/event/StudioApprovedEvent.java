package com.novaplay.module.studio.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class StudioApprovedEvent extends AbstractDomainEvent {

    private final Long studioId;
    private final Long ownerId;

    public StudioApprovedEvent(Long studioId, Long ownerId) {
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
