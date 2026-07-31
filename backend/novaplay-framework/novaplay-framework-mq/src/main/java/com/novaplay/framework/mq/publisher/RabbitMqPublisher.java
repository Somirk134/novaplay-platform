package com.novaplay.framework.mq.publisher;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * RabbitMQ publisher implementation.
 */
@RequiredArgsConstructor
public class RabbitMqPublisher implements MqPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(String exchange, String routingKey, EventEnvelope<?> envelope) {
        rabbitTemplate.convertAndSend(exchange, routingKey, JsonUtils.toJson(envelope));
    }

    @Override
    public void publishDomainEvent(String routingKey, EventEnvelope<?> envelope) {
        publish(MqConstants.DOMAIN_EVENTS_EXCHANGE, routingKey, envelope);
    }
}
