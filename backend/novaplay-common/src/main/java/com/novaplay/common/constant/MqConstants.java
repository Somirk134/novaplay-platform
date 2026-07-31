package com.novaplay.common.constant;

/**
 * Message queue naming constants.
 */
public final class MqConstants {

    private MqConstants() {
    }

    public static final String DOMAIN_EVENTS_EXCHANGE = "novaplay.domain.events";
    public static final String DEAD_LETTER_EXCHANGE = "novaplay.dlx";
    public static final String DEAD_LETTER_QUEUE = "novaplay.dlx.queue";
    public static final String DEAD_LETTER_ROUTING_KEY = "novaplay.dlx.#";
    public static final String EVENT_ID_HEADER = "eventId";
    public static final String EVENT_TYPE_HEADER = "eventType";
    public static final String EVENT_VERSION_HEADER = "eventVersion";
    public static final String TRACE_ID_HEADER = "traceId";
    public static final String RETRY_COUNT_HEADER = "x-novaplay-retry-count";
    public static final int DEFAULT_MAX_RETRY = 3;
}
