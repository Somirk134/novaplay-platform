package com.novaplay.module.payment.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class RefundSuccessEvent extends AbstractDomainEvent {

    private final Long refundId;
    private final String refundNo;
    private final Long orderId;
    private final Long refundAmount;

    public RefundSuccessEvent(Long refundId, String refundNo, Long orderId, Long refundAmount) {
        this.refundId = refundId;
        this.refundNo = refundNo;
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
