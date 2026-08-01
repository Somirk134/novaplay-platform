package com.novaplay.module.search.domain.service;

public final class SearchHistorySpecification {
    public static final int MAX_HISTORY_COUNT = 50;

    private SearchHistorySpecification() {}

    public static boolean isOwnedByUser(Long historyUserId, Long operatorUserId) {
        return historyUserId != null && historyUserId.equals(operatorUserId);
    }

    public static boolean exceedsLimit(long currentCount) {
        return currentCount >= MAX_HISTORY_COUNT;
    }
}
