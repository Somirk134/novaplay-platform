package com.novaplay.module.payment.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class RefundFailedEvent extends AbstractDomainEvent {

    private final Long refundId;
    private final String refundNo;
    private final Long orderId;

    public RefundFailedEvent(Long refundId, String refundNo, Long orderId) {
        this.refundId = refundId;
        this.refundNo = refundNo;
        this.orderId = orderId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(refundId);
    }

    @Override
    public String getAggregateType() {
        return "RefundOrder";
    }
}
