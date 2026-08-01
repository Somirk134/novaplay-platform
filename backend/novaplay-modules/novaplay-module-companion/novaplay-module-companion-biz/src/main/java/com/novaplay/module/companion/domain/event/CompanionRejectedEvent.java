package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionRejectedEvent extends AbstractDomainEvent {

    private final Long applyId;
    private final Long userId;

    public CompanionRejectedEvent(Long applyId, Long userId) {
        this.applyId = applyId;
        this.userId = userId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(applyId);
    }

    @Override
    public String getAggregateType() {
        return "CompanionApply";
    }
}
