package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewDeletedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final String deleteReason;
    private final Long operatorId;
    public ReviewDeletedEvent(Long reviewId, String deleteReason, Long operatorId) {
        this.reviewId = reviewId;
        this.deleteReason = deleteReason;
        this.operatorId = operatorId;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
