package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.application.service.OrderApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderPaymentRefundSuccessConsumer")
public class PaymentRefundSuccessConsumer extends AbstractEventConsumer<PaymentRefundSuccessConsumer.Payload> {

    public static final String QUEUE = "order.payment.refund.success.queue";
    public static final String ROUTING_KEY = "payment.refund.success";

    private final OrderApplicationService applicationService;

    public PaymentRefundSuccessConsumer(OrderApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getOrderId() == null) {
            log.warn("PaymentRefundSuccessConsumer received empty payload");
            return;
        }
        applicationService.onRefundSuccess(payload.getOrderId(), payload.getRefundAmount());
    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long refundAmount;
    }
}
