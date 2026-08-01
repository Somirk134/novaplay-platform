package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;

public class SearchDomainService {
    private final SearchGateway searchGateway;

    public SearchDomainService(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public SearchResult execute(SearchCondition condition) {
        return searchGateway.search(condition);
    }
}
