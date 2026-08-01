package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewStatisticsChangedEvent extends AbstractDomainEvent {
    private final String targetType;
    private final Long targetId;
    private final java.math.BigDecimal avgRating;
    private final long reviewCount;
    public ReviewStatisticsChangedEvent(String targetType, Long targetId, java.math.BigDecimal avgRating, long reviewCount) {
        this.targetType = targetType;
        this.targetId = targetId;
        this.avgRating = avgRating;
        this.reviewCount = reviewCount;
    }

    @Override public String getAggregateId() { return String.valueOf(targetId); }
    @Override public String getAggregateType() { return "Review"; }
}
