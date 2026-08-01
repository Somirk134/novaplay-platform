package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class FeedChangedDomainEvent extends AbstractDomainEvent {
    private final String feedType;
    private final Long ownerId;

    public FeedChangedDomainEvent(String feedType, Long ownerId) {
        this.feedType = feedType;
        this.ownerId = ownerId;
    }

    @Override public String getAggregateId() { return String.valueOf(feedType); }
    @Override public String getAggregateType() { return "Feed"; }
}
