package com.novaplay.module.payment.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.payment.application.command.CreatePaymentCommand;
import com.novaplay.module.payment.application.service.PaymentApplicationService;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.gateway.OrderGateway;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.order.api.dto.OrderDTO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("paymentOrderCreatedConsumer")
@Profile("!standalone")
public class OrderCreatedConsumer extends AbstractEventConsumer<OrderCreatedConsumer.Payload> {

    public static final String QUEUE = "payment.order.created.queue";
    public static final String ROUTING_KEY = OrderEventTopics.CREATED;

    private final PaymentApplicationService applicationService;
    private final OrderGateway orderGateway;
    private final PaymentRepository paymentRepository;

    public OrderCreatedConsumer(PaymentApplicationService applicationService,
                                OrderGateway orderGateway,
                                PaymentRepository paymentRepository) {
        super(Payload.class);
        this.applicationService = applicationService;
        this.orderGateway = orderGateway;
        this.paymentRepository = paymentRepository;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();
        if (payload == null || payload.getOrderId() == null) {
            log.warn("OrderCreatedConsumer received empty payload");
            return;
        }
        if (paymentRepository.findByOrderId(payload.getOrderId()).isPresent()) {
            log.debug("Payment already exists for orderId={}", payload.getOrderId());
            return;
        }
        OrderDTO order = orderGateway.getOrder(payload.getOrderId())
                .orElseThrow(() -> new IllegalStateException("Order not found: " + payload.getOrderId()));
        CreatePaymentCommand cmd = new CreatePaymentCommand();
        cmd.setOrderId(payload.getOrderId());
        cmd.setOrderNo(payload.getOrderNo());
        cmd.setUserId(payload.getUserId());
        cmd.setTotalAmount(order.getTotalAmount());
        cmd.setPayAmount(order.getPayAmount());
        cmd.setDiscountAmount(order.getDiscountAmount());
        cmd.setBalanceAmount(0L);
        cmd.setThirdAmount(order.getPayAmount());
        cmd.setPayChannel(PayChannel.WECHAT);
        cmd.setIdempotentKey("pay:order:" + payload.getOrderId());
        applicationService.createPayment(cmd);
    }

    @Data
    public static class Payload {
        private Long orderId;
        private String orderNo;
        private Long userId;
        private Long companionId;
    }
}
