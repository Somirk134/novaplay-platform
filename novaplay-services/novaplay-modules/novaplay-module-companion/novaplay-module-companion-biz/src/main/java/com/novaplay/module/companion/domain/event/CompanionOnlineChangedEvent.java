package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionOnlineChangedEvent extends AbstractDomainEvent {

    private final Long companionId;
    private final String status;

    public CompanionOnlineChangedEvent(Long companionId, String status) {
        this.companionId = companionId;
        this.status = status;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(companionId);
    }

    @Override
    public String getAggregateType() {
        return "OnlineStatus";
    }
}
