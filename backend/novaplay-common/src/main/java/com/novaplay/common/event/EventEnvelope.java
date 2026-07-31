package com.novaplay.common.event;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Standard domain event envelope for MQ transport.
 */
@Data
public class EventEnvelope<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private String version;
    private T payload;
}
