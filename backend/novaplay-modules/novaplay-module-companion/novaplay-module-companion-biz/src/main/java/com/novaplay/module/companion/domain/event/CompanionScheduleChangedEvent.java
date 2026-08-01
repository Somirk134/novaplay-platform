package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionScheduleChangedEvent extends AbstractDomainEvent {

    private final Long scheduleId;
    private final Long companionId;

    public CompanionScheduleChangedEvent(Long scheduleId, Long companionId) {
        this.scheduleId = scheduleId;
        this.companionId = companionId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(scheduleId);
    }

    @Override
    public String getAggregateType() {
        return "CompanionSchedule";
    }
}
