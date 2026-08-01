package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewApprovedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final Long companionId;
    private final java.math.BigDecimal overallScore;
    public ReviewApprovedEvent(Long reviewId, Long companionId, java.math.BigDecimal overallScore) {
        this.reviewId = reviewId;
        this.companionId = companionId;
        this.overallScore = overallScore;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
