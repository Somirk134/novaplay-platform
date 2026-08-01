package com.novaplay.module.marketing.infrastructure.support;

public final class MarketingMqConstants {
    private MarketingMqConstants() {}
    public static final String MARKETING_EXCHANGE = "novaplay.marketing.exchange";
    public static final String INBOUND_QUEUE = "novaplay.marketing.inbound.queue";
    public static final String DLQ = "novaplay.marketing.dlq";
    public static final String DLX = "novaplay.marketing.dlx";
}
