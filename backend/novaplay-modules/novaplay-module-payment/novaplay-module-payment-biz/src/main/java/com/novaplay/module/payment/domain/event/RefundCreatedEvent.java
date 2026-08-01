package com.novaplay.module.payment.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class RefundCreatedEvent extends AbstractDomainEvent {

    private final Long refundId;
    private final String refundNo;
    private final Long paymentId;
    private final Long orderId;
    private final Long refundAmount;

    public RefundCreatedEvent(Long refundId, String refundNo, Long paymentId, Long orderId, Long refundAmount) {
        this.refundId = refundId;
        this.refundNo = refundNo;
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.refundAmount = refundAmount;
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
