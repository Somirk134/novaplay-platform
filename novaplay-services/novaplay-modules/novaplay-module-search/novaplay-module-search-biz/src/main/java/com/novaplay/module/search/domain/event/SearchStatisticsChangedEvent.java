package com.novaplay.module.search.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class SearchStatisticsChangedEvent extends AbstractDomainEvent {
    private final String dimension;
    private final String key;
    private final long searchCount;
    private final long clickCount;

    public SearchStatisticsChangedEvent(String dimension, String key, long searchCount, long clickCount) {
        this.dimension = dimension;
        this.key = key;
        this.searchCount = searchCount;
        this.clickCount = clickCount;
    }

    @Override public String getAggregateId() { return String.valueOf(key); }
    @Override public String getAggregateType() { return "Search"; }
}
