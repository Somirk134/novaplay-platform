package com.novaplay.module.search.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.search.application.support.SearchCacheKeys;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchCacheGatewayImpl implements SearchCacheGateway {
    private final CacheService cacheService;

    @Override public void evictHistory(Long userId) { cacheService.delete(SearchCacheKeys.history(userId)); }
    @Override public Optional<List<SearchHistory>> getHistory(Long userId) {
        return cacheService.get(SearchCacheKeys.history(userId), List.class).map(v -> (List<SearchHistory>) v);
    }
    @Override public void putHistory(Long userId, List<SearchHistory> histories) {
        cacheService.set(SearchCacheKeys.history(userId), histories, SearchCacheKeys.HISTORY_TTL);
    }
    @Override public void evictHot() { cacheService.delete(SearchCacheKeys.hot()); }
    @Override public Optional<List<HotKeyword>> getHot() {
        return cacheService.get(SearchCacheKeys.hot(), List.class).map(v -> (List<HotKeyword>) v);
    }
    @Override public void putHot(List<HotKeyword> keywords) {
        cacheService.set(SearchCacheKeys.hot(), keywords, SearchCacheKeys.HOT_TTL);
    }
    @Override public void evictSuggest(String prefix) { cacheService.delete(SearchCacheKeys.suggest(prefix)); }
    @Override public Optional<List<SearchSuggestion>> getSuggest(String prefix) {
        return cacheService.get(SearchCacheKeys.suggest(prefix), List.class).map(v -> (List<SearchSuggestion>) v);
    }
    @Override public void putSuggest(String prefix, List<SearchSuggestion> suggestions) {
        cacheService.set(SearchCacheKeys.suggest(prefix), suggestions, SearchCacheKeys.SUGGEST_TTL);
    }
    @Override public void evictSearchCache(String queryHash) { cacheService.delete(SearchCacheKeys.searchCache(queryHash)); }
    @Override public Optional<SearchResult> getSearchCache(String queryHash) {
        return cacheService.get(SearchCacheKeys.searchCache(queryHash), SearchResult.class);
    }
    @Override public void putSearchCache(String queryHash, SearchResult result) {
        cacheService.set(SearchCacheKeys.searchCache(queryHash), result, SearchCacheKeys.SEARCH_CACHE_TTL);
    }
}
