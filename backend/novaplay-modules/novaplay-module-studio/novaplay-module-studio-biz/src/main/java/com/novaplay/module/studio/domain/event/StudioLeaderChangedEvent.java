package com.novaplay.module.studio.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class StudioLeaderChangedEvent extends AbstractDomainEvent {

    private final Long studioId;
    private final Long newOwnerCompanionId;
    private final Long newOwnerUserId;

    public StudioLeaderChangedEvent(Long studioId, Long newOwnerCompanionId, Long newOwnerUserId) {
        this.studioId = studioId;
        this.newOwnerCompanionId = newOwnerCompanionId;
        this.newOwnerUserId = newOwnerUserId;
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
