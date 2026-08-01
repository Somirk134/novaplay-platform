package com.novaplay.common.event;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Standard domain event envelope for MQ transport.
 */
@Data
public class EventEnvelope<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String DEFAULT_VERSION = "1.0";

    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private String version;
    private T payload;

    public static <T> EventEnvelope<T> of(String eventType, T payload) {
        EventEnvelope<T> envelope = new EventEnvelope<>();
        envelope.setEventId(UUID.randomUUID().toString().replace("-", ""));
        envelope.setEventType(eventType);
        envelope.setTimestamp(LocalDateTime.now());
        envelope.setVersion(DEFAULT_VERSION);
        envelope.setPayload(payload);
        return envelope;
    }
}
