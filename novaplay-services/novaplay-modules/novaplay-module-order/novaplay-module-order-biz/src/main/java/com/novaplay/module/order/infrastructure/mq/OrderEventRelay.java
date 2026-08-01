package com.novaplay.module.order.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.order.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(OrderCreatedEvent e) { relay(OrderEventTopics.CREATED, e); }

    @EventListener
    public void on(OrderPaidEvent e) { relay(OrderEventTopics.PAID, e); }

    @EventListener
    public void on(OrderAcceptedEvent e) { relay(OrderEventTopics.ACCEPTED, e); }

    @EventListener
    public void on(OrderStartedEvent e) { relay(OrderEventTopics.STARTED, e); }

    @EventListener
    public void on(OrderFinishedEvent e) { relay(OrderEventTopics.FINISHED, e); }

    @EventListener
    public void on(OrderCompletedEvent e) { relay(OrderEventTopics.COMPLETED, e); }

    @EventListener
    public void on(OrderCancelledEvent e) { relay(OrderEventTopics.CANCELLED, e); }

    @EventListener
    public void on(OrderRefundAppliedEvent e) { relay(OrderEventTopics.REFUND_APPLIED, e); }

    @EventListener
    public void on(OrderRefundSuccessEvent e) { relay(OrderEventTopics.REFUND_SUCCESS, e); }

    @EventListener
    public void on(OrderClosedEvent e) { relay(OrderEventTopics.CLOSED, e); }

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
