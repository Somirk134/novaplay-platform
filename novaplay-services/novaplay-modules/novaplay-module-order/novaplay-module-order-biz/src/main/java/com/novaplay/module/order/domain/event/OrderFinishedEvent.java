package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderFinishedEvent extends AbstractDomainEvent {

    private final Long orderId;
    private final Long companionId;

    public OrderFinishedEvent(Long orderId, Long companionId) {
        this.orderId = orderId;
        this.companionId = companionId;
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
