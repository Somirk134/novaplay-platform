package com.novaplay.module.operation.application.support;

import java.time.Duration;

public final class OperationCacheKeys {
    private OperationCacheKeys() {}

    public static final Duration BANNER_TTL = Duration.ofMinutes(5);
    public static final Duration ANNOUNCEMENT_TTL = Duration.ofMinutes(5);
    public static final Duration CAMPAIGN_TTL = Duration.ofMinutes(5);
    public static final Duration RECOMMEND_TTL = Duration.ofMinutes(5);
    public static final Duration HOME_TTL = Duration.ofMinutes(10);
    public static final Duration STARTUP_TTL = Duration.ofMinutes(10);
    public static final Duration VERSION_TTL = Duration.ofMinutes(10);
    public static final Duration SENSITIVE_TTL = Duration.ofMinutes(30);
    public static final Duration MQ_IDEMPOTENT_TTL = Duration.ofHours(24);

    public static String banner(String slot) { return "ops:banner:" + slot; }
    public static String announcement(String scope) { return "ops:announcement:" + scope; }
    public static String campaign(String code) { return "ops:campaign:" + code; }
    public static String campaignList(String status) { return "ops:campaign:list:" + status; }
    public static String recommend(String slotCode) { return "ops:recommend:" + slotCode; }
    public static String home(String channel) { return "ops:home:" + channel; }
    public static String startup(String platform) { return "ops:startup:" + platform; }
    public static String version(String platform) { return "ops:version:" + platform; }
    public static String sensitiveDict() { return "ops:sensitive:dict"; }
    public static String mqIdempotent(String eventId) { return "ops:mq:idempotent:" + eventId; }
}
