package com.novaplay.module.search.infrastructure.gateway;

import com.novaplay.framework.es.dto.SearchRequest;
import com.novaplay.framework.es.dto.SearchResponse;
import com.novaplay.framework.es.dto.SuggestRequest;
import com.novaplay.framework.es.dto.SuggestResponse;
import com.novaplay.framework.es.spi.SearchProvider;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchGatewayImpl implements SearchGateway {
    private final SearchProvider searchProvider;

    @Override
    public SearchResult search(SearchCondition condition) {
        SearchType type = condition.getSearchTypes() == null || condition.getSearchTypes().isEmpty()
                ? SearchType.GLOBAL : condition.getSearchTypes().get(0);
        SearchRequest request = SearchRequest.builder()
                .index(indexFor(type))
                .keyword(condition.getKeyword())
                .searchTypes(condition.getSearchTypes() == null ? null :
                        condition.getSearchTypes().stream().map(Enum::name).toList())
                .filters(condition.getFilters())
                .pageNum(Math.max(1, condition.getPage()))
                .pageSize(Math.max(1, condition.getSize()))
                .build();
        SearchResponse response = searchProvider.search(request);
        return SearchResult.builder()
                .total(response.getTotal())
                .took(response.getTook())
                .page(condition.getPage())
                .size(condition.getSize())
                .items(response.getItems() == null ? List.of() : response.getItems().stream()
                        .map(item -> SearchResult.SearchResultItem.builder()
                                .docType(item.getType())
                                .title(item.getTitle())
                                .score(item.getScore())
                                .highlight(item.getHighlight())
                                .build())
                        .collect(Collectors.toList()))
                .aggregations(response.getAggregations())
                .build();
    }

    @Override
    public List<SearchSuggestion> suggest(String prefix, String searchType, int limit) {
        SuggestRequest request = SuggestRequest.builder()
                .index(indexFor(SearchType.from(searchType)))
                .text(prefix)
                .size(limit)
                .build();
        SuggestResponse response = searchProvider.suggest(request);
        if (response.getSuggestions() == null) return List.of();
        return response.getSuggestions().stream()
                .map(s -> SearchSuggestion.builder()
                        .text(s.getTitle())
                        .type(s.getType())
                        .score(s.getScore() == null ? 0 : s.getScore())
                        .build())
                .collect(Collectors.toList());
    }

    private String indexFor(SearchType type) {
        return switch (type) {
            case GAME -> "game_index";
            case COMPANION -> "companion_index";
            case SERVICE -> "service_index";
            case STUDIO -> "studio_index";
            case REVIEW -> "review_index";
            default -> "global_index";
        };
    }
}
