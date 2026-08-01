package com.novaplay.module.search.api.event;

/**
 * Search domain event routing keys on the unified domain events exchange.
 */
public final class SearchEventTopics {

    private SearchEventTopics() {
    }

    public static final String STATISTICS_CHANGED = "search.statistics.changed";
    public static final String HOT_UPDATED = "search.hot.updated";
    public static final String SUGGEST_UPDATED = "search.suggest.updated";
}
