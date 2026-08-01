package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CheckInCompletedDomainEvent extends AbstractDomainEvent {
    private final Long userId;
    private final int continuousDays;
    private final Long checkInRecordId;

    public CheckInCompletedDomainEvent(Long userId, int continuousDays, Long checkInRecordId) {
        this.userId = userId;
        this.continuousDays = continuousDays;
        this.checkInRecordId = checkInRecordId;
    }

    @Override public String getAggregateId() { return String.valueOf(checkInRecordId); }
    @Override public String getAggregateType() { return "CheckInRecord"; }
}
