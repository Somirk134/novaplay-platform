package com.novaplay.common.event;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base class for domain events published inside the application.
 *
 * <p>Subclasses only need to carry business payload and implement
 * {@link #getAggregateId()} / {@link #getAggregateType()}.
 */
@Getter
public abstract class AbstractDomainEvent implements DomainEvent {

    private static final String DEFAULT_VERSION = "1.0";

    private final String eventId = UUID.randomUUID().toString().replace("-", "");
    private final LocalDateTime occurredAt = LocalDateTime.now();
    private final String version = DEFAULT_VERSION;

    @Override
    public String getEventType() {
        return getClass().getSimpleName();
    }
}
