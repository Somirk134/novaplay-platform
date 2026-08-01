package com.novaplay.module.studio.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class StudioMemberJoinedEvent extends AbstractDomainEvent {

    private final Long studioId;
    private final Long companionId;
    private final Long userId;

    public StudioMemberJoinedEvent(Long studioId, Long companionId, Long userId) {
        this.studioId = studioId;
        this.companionId = companionId;
        this.userId = userId;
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
