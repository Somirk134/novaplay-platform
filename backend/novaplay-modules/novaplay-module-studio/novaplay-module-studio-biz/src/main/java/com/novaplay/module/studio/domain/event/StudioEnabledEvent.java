package com.novaplay.module.studio.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class StudioEnabledEvent extends AbstractDomainEvent {

    private final Long studioId;

    public StudioEnabledEvent(Long studioId) {
        this.studioId = studioId;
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
