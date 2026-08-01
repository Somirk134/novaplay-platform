package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;

public final class SearchHistoryFactory {
    private SearchHistoryFactory() {}

    public static SearchHistory create(Long userId, String keyword, SearchType searchType,
                                       String clientType, java.time.LocalDateTime now) {
        return SearchHistory.create(userId, Keyword.of(keyword), searchType, clientType, now);
    }
}
