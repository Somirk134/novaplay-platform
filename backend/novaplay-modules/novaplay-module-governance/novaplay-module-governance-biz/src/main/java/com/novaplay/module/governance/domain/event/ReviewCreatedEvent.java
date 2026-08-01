package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewCreatedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final Long orderId;
    private final Long userId;
    private final Long companionId;
    private final String status;
    public ReviewCreatedEvent(Long reviewId, Long orderId, Long userId, Long companionId, String status) {
        this.reviewId = reviewId;
        this.orderId = orderId;
        this.userId = userId;
        this.companionId = companionId;
        this.status = status;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
