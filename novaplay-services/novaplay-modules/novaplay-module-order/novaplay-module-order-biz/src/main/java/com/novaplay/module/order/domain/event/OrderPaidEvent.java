package com.novaplay.module.order.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class OrderPaidEvent extends AbstractDomainEvent {

    private final Long orderId;
    private final String orderNo;
    private final Long userId;
    private final Long companionId;
    private final Long payAmount;

    public OrderPaidEvent(Long orderId, String orderNo, Long userId, Long companionId, Long payAmount) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.userId = userId;
        this.companionId = companionId;
        this.payAmount = payAmount;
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
