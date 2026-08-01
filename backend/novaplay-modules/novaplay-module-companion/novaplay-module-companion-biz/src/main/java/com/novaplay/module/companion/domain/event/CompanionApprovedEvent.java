package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionApprovedEvent extends AbstractDomainEvent {

    private final Long companionId;
    private final Long userId;

    public CompanionApprovedEvent(Long companionId, Long userId) {
        this.companionId = companionId;
        this.userId = userId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(companionId);
    }

    @Override
    public String getAggregateType() {
        return "Companion";
    }
}
