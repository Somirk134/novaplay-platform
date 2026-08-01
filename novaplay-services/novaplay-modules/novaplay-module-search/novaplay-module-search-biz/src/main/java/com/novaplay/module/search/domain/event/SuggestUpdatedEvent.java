package com.novaplay.module.search.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class SuggestUpdatedEvent extends AbstractDomainEvent {
    private final String prefix;
    private final int count;

    public SuggestUpdatedEvent(String prefix, int count) {
        this.prefix = prefix;
        this.count = count;
    }

    @Override public String getAggregateId() { return String.valueOf(prefix); }
    @Override public String getAggregateType() { return "Search"; }
}
