package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionApplySubmittedEvent extends AbstractDomainEvent {

    private final Long applyId;
    private final Long userId;

    public CompanionApplySubmittedEvent(Long applyId, Long userId) {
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
