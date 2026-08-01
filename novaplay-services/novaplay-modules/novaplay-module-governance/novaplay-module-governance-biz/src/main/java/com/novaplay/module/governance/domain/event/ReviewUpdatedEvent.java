package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewUpdatedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final String changeType;
    public ReviewUpdatedEvent(Long reviewId, String changeType) {
        this.reviewId = reviewId;
        this.changeType = changeType;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
