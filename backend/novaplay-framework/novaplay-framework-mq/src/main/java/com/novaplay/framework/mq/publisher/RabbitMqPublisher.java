package com.novaplay.framework.mq.publisher;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.common.util.TraceUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * RabbitMQ publisher implementation.
 *
 * <p>Serializes the envelope as JSON and carries eventId/eventType/
 * version/traceId as message headers for consumer-side correlation.
 */
@Slf4j
@RequiredArgsConstructor
public class RabbitMqPublisher implements MqPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(String exchange, String routingKey, EventEnvelope<?> envelope) {
        String body = JsonUtils.toJson(envelope);
        rabbitTemplate.convertAndSend(exchange, routingKey, body, message -> {
            MessageProperties properties = message.getMessageProperties();
            properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            properties.setContentEncoding(StandardCharsets.UTF_8.name());
            properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            properties.setMessageId(envelope.getEventId());
            properties.setHeader(MqConstants.EVENT_ID_HEADER, envelope.getEventId());
            properties.setHeader(MqConstants.EVENT_TYPE_HEADER, envelope.getEventType());
            properties.setHeader(MqConstants.EVENT_VERSION_HEADER, envelope.getVersion());
            String traceId = TraceUtils.getTraceId();
            if (StringUtils.hasText(traceId)) {
                properties.setHeader(MqConstants.TRACE_ID_HEADER, traceId);
            }
            return message;
        });
        log.debug("Published event: exchange={}, routingKey={}, eventId={}, type={}",
                exchange, routingKey, envelope.getEventId(), envelope.getEventType());
    }

    @Override
    public void publishDomainEvent(String routingKey, EventEnvelope<?> envelope) {
        publish(MqConstants.DOMAIN_EVENTS_EXCHANGE, routingKey, envelope);
    }
}
