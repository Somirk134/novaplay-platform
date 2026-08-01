package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderClosedEvent extends AbstractDomainEvent {

    private final Long orderId;

    public OrderClosedEvent(Long orderId) {
        this.orderId = orderId;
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
