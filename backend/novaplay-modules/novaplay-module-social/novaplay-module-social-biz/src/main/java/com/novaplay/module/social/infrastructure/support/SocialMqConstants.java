package com.novaplay.module.social.infrastructure.support;

public final class SocialMqConstants {
    private SocialMqConstants() {}
    public static final String SOCIAL_EXCHANGE = "novaplay.social.exchange";
    public static final String INBOUND_QUEUE = "novaplay.social.inbound.queue";
    public static final String FEED_PROJECTION_QUEUE = "novaplay.social.feed.projection.queue";
    public static final String DLQ = "novaplay.social.dlq";
    public static final String DLX = "novaplay.social.dlx";
}
