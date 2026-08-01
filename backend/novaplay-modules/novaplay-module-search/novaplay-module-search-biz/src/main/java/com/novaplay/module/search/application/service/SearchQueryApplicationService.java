package com.novaplay.module.search.application.service;

import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.SearchHistoryDTO;
import com.novaplay.module.search.api.dto.SearchResultDTO;
import com.novaplay.module.search.api.dto.SearchSuggestionDTO;
import com.novaplay.module.search.application.assembler.SearchAssembler;
import com.novaplay.module.search.application.query.*;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.enums.SortType;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.domain.service.SearchDomainService;
import com.novaplay.module.search.domain.service.SuggestDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchQueryApplicationService {
    private final SearchDomainService searchDomainService;
    private final SuggestDomainService suggestDomainService;
    private final SearchHistoryRepository historyRepository;
    private final HotKeywordRepository hotKeywordRepository;
    private final SearchCacheGateway cacheGateway;

    public SearchResultDTO globalSearch(GlobalSearchQuery query) {
        return search(buildCondition(query.getKeyword(), SearchType.GLOBAL, query.getSearchTypes(),
                query.getFilters(), query.getSort(), query.getPage(), query.getSize()));
    }

    public SearchResultDTO gameSearch(GameSearchQuery query) {
        return search(buildCondition(query.getKeyword(), SearchType.GAME, List.of("GAME"),
                query.getFilters(), null, query.getPage(), query.getSize()));
    }

    public SearchResultDTO companionSearch(CompanionSearchQuery query) {
        Map<String, Object> filters = query.getFilters();
        if (query.getGameId() != null) {
            filters = filters == null ? new java.util.HashMap<>() : new java.util.HashMap<>(filters);
            filters.put("gameId", query.getGameId());
        }
        return search(buildCondition(query.getKeyword(), SearchType.COMPANION, List.of("COMPANION"),
                filters, query.getSort(), query.getPage(), query.getSize()));
    }

    public SearchResultDTO serviceSearch(ServiceSearchQuery query) {
        Map<String, Object> filters = null;
        if (query.getGameId() != null) {
            filters = Map.of("gameId", query.getGameId());
        }
        return search(buildCondition(query.getKeyword(), SearchType.SERVICE, List.of("SERVICE"),
                filters, null, query.getPage(), query.getSize()));
    }

    public SearchResultDTO studioSearch(StudioSearchQuery query) {
        return search(buildCondition(query.getKeyword(), SearchType.STUDIO, List.of("STUDIO"),
                null, null, query.getPage(), query.getSize()));
    }

    public SearchResultDTO reviewSearch(ReviewSearchQuery query) {
        Map<String, Object> filters = null;
        if (query.getCompanionId() != null) {
            filters = Map.of("companionId", query.getCompanionId());
        }
        return search(buildCondition(query.getKeyword(), SearchType.REVIEW, List.of("REVIEW"),
                filters, null, query.getPage(), query.getSize()));
    }

    public List<SearchSuggestionDTO> suggest(SuggestQuery query) {
        String prefix = query.getPrefix();
        return cacheGateway.getSuggest(prefix)
                .map(list -> list.stream().map(SearchAssembler::toSuggestionDTO).collect(Collectors.toList()))
                .orElseGet(() -> {
                    var suggestions = suggestDomainService.suggest(prefix, query.getSearchType(),
                            query.getLimit() == null ? 10 : query.getLimit());
                    cacheGateway.putSuggest(prefix, suggestions);
                    return suggestions.stream().map(SearchAssembler::toSuggestionDTO).collect(Collectors.toList());
                });
    }

    public List<HotKeywordDTO> hotKeywords(HotKeywordQuery query) {
        int limit = query.getLimit() == null ? 10 : query.getLimit();
        SearchType type = SearchType.from(query.getSearchType());
        return hotKeywordRepository.findTopByType(type, limit).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList());
    }

    public List<SearchHistoryDTO> searchHistory(SearchHistoryQuery query) {
        int limit = query.getLimit() == null ? 20 : query.getLimit();
        return historyRepository.findByUserId(query.getUserId(), limit).stream()
                .map(SearchAssembler::toHistoryDTO).collect(Collectors.toList());
    }

    private SearchResultDTO search(SearchCondition condition) {
        String hash = hashCondition(condition);
        return cacheGateway.getSearchCache(hash)
                .map(SearchAssembler::toResultDTO)
                .orElseGet(() -> {
                    SearchResult result = searchDomainService.execute(condition);
                    cacheGateway.putSearchCache(hash, result);
                    return SearchAssembler.toResultDTO(result);
                });
    }

    private SearchCondition buildCondition(String keyword, SearchType defaultType, List<String> types,
                                           Map<String, Object> filters, String sort,
                                           Integer page, Integer size) {
        List<SearchType> searchTypes = types == null ? List.of(defaultType) :
                types.stream().map(SearchType::from).collect(Collectors.toList());
        return SearchCondition.builder()
                .keyword(keyword)
                .searchTypes(searchTypes)
                .filters(filters)
                .sortType(SortType.from(sort))
                .page(page == null || page < 1 ? 1 : page)
                .size(size == null || size < 1 ? 20 : Math.min(size, 50))
                .build();
    }

    private String hashCondition(SearchCondition condition) {
        try {
            String raw = condition.getKeyword() + condition.getSearchTypes() + condition.getPage() + condition.getSize();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return String.valueOf(condition.hashCode());
        }
    }
}
