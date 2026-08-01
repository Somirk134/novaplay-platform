package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import java.util.List;

public class SuggestDomainService {
    private final SearchGateway searchGateway;

    public SuggestDomainService(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public List<SearchSuggestion> suggest(String prefix, String searchType, int limit) {
        if (prefix == null || prefix.isBlank()) {
            return List.of();
        }
        return searchGateway.suggest(prefix, searchType, limit);
    }
}
