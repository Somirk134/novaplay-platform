package com.novaplay.common.constant;

/**
 * Message queue naming constants.
 */
public final class MqConstants {

    private MqConstants() {
    }

    public static final String DOMAIN_EVENTS_EXCHANGE = "novaplay.domain.events";
    public static final String EVENT_ID_HEADER = "eventId";
    public static final String EVENT_TYPE_HEADER = "eventType";
    public static final String EVENT_VERSION_HEADER = "eventVersion";
}
