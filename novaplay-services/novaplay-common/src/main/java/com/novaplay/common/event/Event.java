package com.novaplay.common.event;

import java.time.LocalDateTime;

/**
 * Base integration event contract.
 */
public interface Event {

    String getEventId();

    String getEventType();

    LocalDateTime getOccurredAt();

    String getVersion();
}
