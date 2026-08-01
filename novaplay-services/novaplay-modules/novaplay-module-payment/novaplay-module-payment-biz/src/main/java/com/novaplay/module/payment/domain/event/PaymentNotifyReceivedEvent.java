package com.novaplay.module.payment.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class PaymentNotifyReceivedEvent extends AbstractDomainEvent {

    private final Long paymentId;
    private final String paymentNo;
    private final String channel;
    private final String verifyResult;

    public PaymentNotifyReceivedEvent(Long paymentId, String paymentNo, String channel, String verifyResult) {
        this.paymentId = paymentId;
        this.paymentNo = paymentNo;
        this.channel = channel;
        this.verifyResult = verifyResult;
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
