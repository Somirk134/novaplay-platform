package com.novaplay.module.search.application.support;

import java.time.Duration;

public final class SearchCacheKeys {
    private SearchCacheKeys() {}

    public static final Duration HISTORY_TTL = Duration.ofDays(7);
    public static final Duration HOT_TTL = Duration.ofHours(1);
    public static final Duration SUGGEST_TTL = Duration.ofMinutes(30);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration SEARCH_CACHE_TTL = Duration.ofMinutes(5);

    public static String history(Long userId) { return "search:history:" + userId; }
    public static String hot() { return "search:hot"; }
    public static String suggest(String prefix) { return "search:suggest:" + prefix; }
    public static String statistics(String dimension, String key) { return "search:statistics:" + dimension + ":" + key; }
    public static String searchCache(String queryHash) { return "search:cache:" + queryHash; }
}
