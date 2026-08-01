package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderRefundSuccessEvent extends AbstractDomainEvent {

    private final Long orderId;
    private final Long userId;
    private final Long refundAmount;

    public OrderRefundSuccessEvent(Long orderId, Long userId, Long refundAmount) {
        this.orderId = orderId;
        this.userId = userId;
        this.refundAmount = refundAmount;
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
