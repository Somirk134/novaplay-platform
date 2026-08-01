package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionGameChangedEvent extends AbstractDomainEvent {

    private final Long companionGameId;
    private final Long companionId;

    public CompanionGameChangedEvent(Long companionGameId, Long companionId) {
        this.companionGameId = companionGameId;
        this.companionId = companionId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(companionGameId);
    }

    @Override
    public String getAggregateType() {
        return "CompanionGame";
    }
}
