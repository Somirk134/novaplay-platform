package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderCompletedEvent extends AbstractDomainEvent {

    private final Long orderId;
    private final Long companionId;
    private final Long studioId;
    private final Long income;

    public OrderCompletedEvent(Long orderId, Long companionId, Long studioId, Long income) {
        this.orderId = orderId;
        this.companionId = companionId;
        this.studioId = studioId;
        this.income = income;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(orderId);
    }

    @Override
    public String getAggregateType() {
        return "Order";
    }
}
