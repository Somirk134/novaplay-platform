package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionAcceptChangedEvent extends AbstractDomainEvent {

    private final Long companionId;
    private final String acceptMode;

    public CompanionAcceptChangedEvent(Long companionId, String acceptMode) {
        this.companionId = companionId;
        this.acceptMode = acceptMode;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(companionId);
    }

    @Override
    public String getAggregateType() {
        return "AcceptStatus";
    }
}
