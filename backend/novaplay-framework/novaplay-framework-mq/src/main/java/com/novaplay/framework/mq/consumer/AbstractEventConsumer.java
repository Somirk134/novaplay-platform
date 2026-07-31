package com.novaplay.framework.mq.consumer;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.common.util.TraceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * Base class for domain event consumers.
 *
 * <p>Restores the producer traceId into MDC, deserializes the
 * {@link EventEnvelope} and delegates to {@link #handleEvent}. Failures
 * are rejected without requeue so they route to the dead letter exchange;
 * in-place retry is reserved for the Spring Retry listener configuration
 * ({@code spring.rabbitmq.listener.simple.retry.*}).
 */
@Slf4j
public abstract class AbstractEventConsumer<T> implements MessageListener {

    private final Class<T> payloadType;

    protected AbstractEventConsumer(Class<T> payloadType) {
        this.payloadType = payloadType;
    }

    @Override
    public void onMessage(Message message) {
        restoreTraceId(message);
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            EventEnvelope<T> envelope = JsonUtils.fromJson(body, EventEnvelope.class, payloadType);
            log.info("Consuming event: type={}, eventId={}", envelope.getEventType(), envelope.getEventId());
            handleEvent(envelope);
        } catch (Exception ex) {
            log.error("Event consumption failed, routing to DLX: queue={}, error={}",
                    message.getMessageProperties().getConsumerQueue(), ex.getMessage(), ex);
            throw new AmqpRejectAndDontRequeueException("Event consumption failed", ex);
        } finally {
            TraceUtils.clear();
        }
    }

    /**
     * Handle the deserialized event; throw to send the message to the DLX.
     */
    protected abstract void handleEvent(EventEnvelope<T> envelope);

    private void restoreTraceId(Message message) {
        Object header = message.getMessageProperties().getHeader(MqConstants.TRACE_ID_HEADER);
        String traceId = header == null ? null : header.toString();
        if (!StringUtils.hasText(traceId)) {
            traceId = TraceUtils.generateTraceId();
        }
        TraceUtils.setTraceId(traceId);
    }
}
