package com.novaplay.module.payment.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class PaymentClosedEvent extends AbstractDomainEvent {

    private final Long paymentId;
    private final String paymentNo;
    private final Long orderId;

    public PaymentClosedEvent(Long paymentId, String paymentNo, Long orderId) {
        this.paymentId = paymentId;
        this.paymentNo = paymentNo;
        this.orderId = orderId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(paymentId);
    }

    @Override
    public String getAggregateType() {
        return "Payment";
    }
}
