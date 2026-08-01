package com.novaplay.module.companion.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

public final class CompanionCacheKeys {

    private CompanionCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "companion:";

    public static final String PROFILE = PREFIX + "profile:";
    public static final Duration PROFILE_TTL = Duration.ofMinutes(15);

    public static final String GAME = PREFIX + "game:";
    public static final Duration GAME_TTL = Duration.ofMinutes(15);

    public static final String PRICE = PREFIX + "price:";
    public static final Duration PRICE_TTL = Duration.ofMinutes(15);

    public static final String SCHEDULE = PREFIX + "schedule:";
    public static final Duration SCHEDULE_TTL = Duration.ofMinutes(30);

    public static final String ONLINE = PREFIX + "online:";
    public static final Duration ONLINE_TTL = Duration.ofSeconds(120);

    public static final String ACCEPT = PREFIX + "accept:";
    public static final Duration ACCEPT_TTL = Duration.ofMinutes(5);

    public static final String STATISTICS = PREFIX + "statistics:";
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);

    public static final String TAG_DICT = PREFIX + "tag:dict";
    public static final Duration TAG_DICT_TTL = Duration.ofHours(1);

    public static String profile(Long companionId) { return PROFILE + companionId; }
    public static String game(Long companionId) { return GAME + companionId; }
    public static String price(Long serviceId) { return PRICE + serviceId; }
    public static String schedule(Long companionId) { return SCHEDULE + companionId; }
    public static String online(Long companionId) { return ONLINE + companionId; }
    public static String accept(Long companionId) { return ACCEPT + companionId; }
    public static String statistics(Long companionId) { return STATISTICS + companionId; }
}
