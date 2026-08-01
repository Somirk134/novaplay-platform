package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class PointChangedDomainEvent extends AbstractDomainEvent {
    private final Long userId;
    private final long delta;
    private final long balance;

    public PointChangedDomainEvent(Long userId, long delta, long balance) {
        this.userId = userId;
        this.delta = delta;
        this.balance = balance;
    }

    @Override public String getAggregateId() { return String.valueOf(userId); }
    @Override public String getAggregateType() { return "PointAccount"; }
}
