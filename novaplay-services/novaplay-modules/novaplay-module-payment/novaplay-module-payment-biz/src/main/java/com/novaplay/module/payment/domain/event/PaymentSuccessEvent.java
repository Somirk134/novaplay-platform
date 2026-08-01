package com.novaplay.module.payment.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class PaymentSuccessEvent extends AbstractDomainEvent {

    private final Long paymentId;
    private final String paymentNo;
    private final Long orderId;
    private final Long userId;
    private final Long payAmount;

    public PaymentSuccessEvent(Long paymentId, String paymentNo, Long orderId, Long userId, Long payAmount) {
        this.paymentId = paymentId;
        this.paymentNo = paymentNo;
        this.orderId = orderId;
        this.userId = userId;
        this.payAmount = payAmount;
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
