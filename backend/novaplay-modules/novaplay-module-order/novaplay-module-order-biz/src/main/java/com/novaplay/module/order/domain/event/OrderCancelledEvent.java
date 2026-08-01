package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderCancelledEvent extends AbstractDomainEvent {

    private final Long orderId;
    private final Long userId;
    private final String reason;

    public OrderCancelledEvent(Long orderId, Long userId, String reason) {
        this.orderId = orderId;
        this.userId = userId;
        this.reason = reason;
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
