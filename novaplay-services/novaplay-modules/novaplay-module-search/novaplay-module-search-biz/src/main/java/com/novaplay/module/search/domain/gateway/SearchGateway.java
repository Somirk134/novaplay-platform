package com.novaplay.module.search.domain.gateway;

import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import java.util.List;

public interface SearchGateway {
    SearchResult search(SearchCondition condition);
    List<SearchSuggestion> suggest(String prefix, String searchType, int limit);
}
