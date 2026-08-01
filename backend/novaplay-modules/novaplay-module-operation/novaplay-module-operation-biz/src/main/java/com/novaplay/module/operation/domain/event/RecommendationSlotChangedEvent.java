package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class RecommendationSlotChangedEvent extends AbstractDomainEvent {
    private final String slotCode;

    public RecommendationSlotChangedEvent(String slotCode) {
        this.slotCode = slotCode;
    }

    @Override public String getAggregateId() { return String.valueOf(slotCode); }
    @Override public String getAggregateType() { return "RecommendationSlot"; }
}
