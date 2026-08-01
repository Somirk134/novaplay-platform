package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderCreatedEvent extends AbstractDomainEvent {

    private final Long orderId;
    private final String orderNo;
    private final Long userId;
    private final Long companionId;

    public OrderCreatedEvent(Long orderId, String orderNo, Long userId, Long companionId) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.userId = userId;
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
