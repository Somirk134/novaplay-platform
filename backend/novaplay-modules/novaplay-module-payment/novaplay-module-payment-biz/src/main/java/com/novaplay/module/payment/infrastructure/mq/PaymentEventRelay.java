package com.novaplay.module.payment.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.payment.api.event.PaymentEventTopics;
import com.novaplay.module.payment.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(PaymentCreatedEvent e) { relay(PaymentEventTopics.CREATED, e); }

    @EventListener
    public void on(PaymentSuccessEvent e) { relay(PaymentEventTopics.SUCCESS, e); }

    @EventListener
    public void on(PaymentFailedEvent e) { relay(PaymentEventTopics.FAILED, e); }

    @EventListener
    public void on(PaymentClosedEvent e) { relay(PaymentEventTopics.CLOSED, e); }

    @EventListener
    public void on(RefundCreatedEvent e) { relay(PaymentEventTopics.REFUND_CREATED, e); }

    @EventListener
    public void on(RefundSuccessEvent e) { relay(PaymentEventTopics.REFUND_SUCCESS, e); }

    @EventListener
    public void on(RefundFailedEvent e) { relay(PaymentEventTopics.REFUND_FAILED, e); }

    @EventListener
    public void on(PaymentNotifyReceivedEvent e) { relay(PaymentEventTopics.NOTIFY_RECEIVED, e); }

    private void relay(String routingKey, Object event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying to {}", routingKey);
            return;
        }
        try {
            String type = event.getClass().getSimpleName();
            publisher.publishDomainEvent(routingKey, EventEnvelope.of(type, event));
        } catch (Exception ex) {
            log.error("Failed to relay to {}", routingKey, ex);
        }
    }
}
