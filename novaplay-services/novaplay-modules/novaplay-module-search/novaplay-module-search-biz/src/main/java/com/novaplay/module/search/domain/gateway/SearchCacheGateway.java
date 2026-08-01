package com.novaplay.module.search.domain.gateway;

import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import java.util.List;
import java.util.Optional;

public interface SearchCacheGateway {
    void evictHistory(Long userId);
    Optional<List<SearchHistory>> getHistory(Long userId);
    void putHistory(Long userId, List<SearchHistory> histories);
    void evictHot();
    Optional<List<HotKeyword>> getHot();
    void putHot(List<HotKeyword> keywords);
    void evictSuggest(String prefix);
    Optional<List<SearchSuggestion>> getSuggest(String prefix);
    void putSuggest(String prefix, List<SearchSuggestion> suggestions);
    void evictSearchCache(String queryHash);
    Optional<SearchResult> getSearchCache(String queryHash);
    void putSearchCache(String queryHash, SearchResult result);
}
