package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionPriceChangedEvent extends AbstractDomainEvent {

    private final Long serviceId;
    private final Long companionId;

    public CompanionPriceChangedEvent(Long serviceId, Long companionId) {
        this.serviceId = serviceId;
        this.companionId = companionId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(serviceId);
    }

    @Override
    public String getAggregateType() {
        return "CompanionService";
    }
}
