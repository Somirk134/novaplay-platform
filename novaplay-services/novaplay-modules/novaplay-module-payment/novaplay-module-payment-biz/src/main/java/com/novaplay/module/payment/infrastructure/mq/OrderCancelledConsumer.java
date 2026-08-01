package com.novaplay.module.payment.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.payment.application.command.ClosePaymentCommand;
import com.novaplay.module.payment.application.service.PaymentApplicationService;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("paymentOrderCancelledConsumer")
@Profile("!standalone")
public class OrderCancelledConsumer extends AbstractEventConsumer<OrderCancelledConsumer.Payload> {

    public static final String QUEUE = "payment.order.cancelled.queue";
    public static final String ROUTING_KEY = OrderEventTopics.CANCELLED;

    private final PaymentApplicationService applicationService;
    private final PaymentRepository paymentRepository;

    public OrderCancelledConsumer(PaymentApplicationService applicationService,
                                  PaymentRepository paymentRepository) {
        super(Payload.class);
        this.applicationService = applicationService;
        this.paymentRepository = paymentRepository;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getOrderId() == null) {
            log.warn("OrderCancelledConsumer received empty payload");
            return;
        }
        paymentRepository.findByOrderId(payload.getOrderId()).ifPresent(payment -> {
            ClosePaymentCommand cmd = new ClosePaymentCommand();
            cmd.setOrderId(payload.getOrderId());
            cmd.setReason(payload.getReason() == null ? "订单取消" : payload.getReason());
            applicationService.closePayment(cmd);
        });
    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long userId;
        private String reason;
    }
}
