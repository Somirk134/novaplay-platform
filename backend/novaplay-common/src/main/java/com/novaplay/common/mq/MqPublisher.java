package com.novaplay.common.mq;

import com.novaplay.common.event.EventEnvelope;

/**
 * Unified message queue publisher contract.
 */
public interface MqPublisher {

    void publish(String exchange, String routingKey, EventEnvelope<?> envelope);

    void publishDomainEvent(String routingKey, EventEnvelope<?> envelope);
}
