package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class SensitiveWordDictionaryChangedEvent extends AbstractDomainEvent {
    private final int changedCount;

    public SensitiveWordDictionaryChangedEvent(int changedCount) {
        this.changedCount = changedCount;
    }

    @Override public String getAggregateId() { return String.valueOf(changedCount); }
    @Override public String getAggregateType() { return "SensitiveWord"; }
}
