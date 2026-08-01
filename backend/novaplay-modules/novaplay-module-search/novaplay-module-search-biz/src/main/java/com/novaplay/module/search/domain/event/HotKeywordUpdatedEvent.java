package com.novaplay.module.search.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class HotKeywordUpdatedEvent extends AbstractDomainEvent {
    private final String keyword;
    private final String searchType;

    public HotKeywordUpdatedEvent(String keyword, String searchType) {
        this.keyword = keyword;
        this.searchType = searchType;
    }

    @Override public String getAggregateId() { return String.valueOf(keyword); }
    @Override public String getAggregateType() { return "Search"; }
}
