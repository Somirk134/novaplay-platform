package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.application.service.OrderApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderPaymentSuccessConsumer")
public class PaymentSuccessConsumer extends AbstractEventConsumer<PaymentSuccessConsumer.Payload> {

    public static final String QUEUE = "order.payment.success.queue";
    public static final String ROUTING_KEY = "payment.success";

    private final OrderApplicationService applicationService;

    public PaymentSuccessConsumer(OrderApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getOrderId() == null) {
            log.warn("PaymentSuccessConsumer received empty payload");
            return;
        }
        applicationService.onPaymentSuccess(payload.getOrderId());
    }

    @Data
    public static class Payload {
        private Long orderId;
        private String paymentNo;
        private Long payAmount;
    }
}
