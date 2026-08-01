package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewRejectedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final String reason;
    public ReviewRejectedEvent(Long reviewId, String reason) {
        this.reviewId = reviewId;
        this.reason = reason;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
