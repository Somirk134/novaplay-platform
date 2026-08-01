# Final part - application services, API, controllers, config, tests, write

add_main("application/assembler/SearchAssembler.java", """
package com.novaplay.module.search.application.assembler;

import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.domain.model.*;
import java.util.stream.Collectors;

public final class SearchAssembler {
    private SearchAssembler() {}

    public static SearchResultDTO toResultDTO(SearchResult result) {
        SearchResultDTO dto = new SearchResultDTO();
        dto.setTotal(result.getTotal());
        dto.setTook(result.getTook());
        dto.setPage(result.getPage());
        dto.setSize(result.getSize());
        dto.setAggregations(result.getAggregations());
        if (result.getItems() != null) {
            dto.setItems(result.getItems().stream().map(SearchAssembler::toItemDTO).collect(Collectors.toList()));
        }
        return dto;
    }

    public static SearchItemDTO toItemDTO(SearchResult.SearchResultItem item) {
        SearchItemDTO dto = new SearchItemDTO();
        dto.setDocType(item.getDocType());
        dto.setBizId(item.getBizId());
        dto.setTitle(item.getTitle());
        dto.setSubtitle(item.getSubtitle());
        dto.setSummary(item.getSummary());
        dto.setCoverUrl(item.getCoverUrl());
        dto.setScore(item.getScore());
        if (item.getPrice() != null) dto.setPrice(java.math.BigDecimal.valueOf(item.getPrice()));
        dto.setTags(item.getTags());
        dto.setHighlight(item.getHighlight());
        return dto;
    }

    public static SearchSuggestionDTO toSuggestionDTO(SearchSuggestion s) {
        SearchSuggestionDTO dto = new SearchSuggestionDTO();
        dto.setText(s.getText());
        dto.setType(s.getType());
        dto.setScore(s.getScore());
        dto.setHighlight(s.getHighlight());
        return dto;
    }

    public static HotKeywordDTO toHotKeywordDTO(HotKeyword h) {
        HotKeywordDTO dto = new HotKeywordDTO();
        dto.setKeyword(h.getKeyword().getValue());
        dto.setHotScore(h.getHotScore().getScore());
        dto.setRank(h.getRankNo());
        dto.setSearchType(h.getSearchType().name());
        return dto;
    }

    public static SearchHistoryDTO toHistoryDTO(SearchHistory h) {
        SearchHistoryDTO dto = new SearchHistoryDTO();
        dto.setHistoryId(h.getId());
        dto.setKeyword(h.getKeyword().getValue());
        dto.setSearchType(h.getSearchType().name());
        dto.setSearchCount(h.getSearchCount());
        dto.setLastSearchedAt(h.getLastSearchedAt());
        return dto;
    }

    public static KeywordStatisticsDTO toKeywordStatisticsDTO(SearchStatistics stats) {
        KeywordStatisticsDTO dto = new KeywordStatisticsDTO();
        dto.setKeyword(stats.getKey());
        dto.setSearchCount(stats.getSearchCount());
        dto.setClickCount(stats.getClickCount());
        dto.setCtr(stats.getCtr());
        return dto;
    }
}
""")

for vo in ["SearchResultVO", "HotKeywordVO", "SearchSuggestionVO", "SearchHistoryVO"]:
    add_main(f"application/vo/{vo}.java", f"""
package com.novaplay.module.search.application.vo;

import lombok.Data;

@Data
public class {vo} {{
    private String keyword;
    private Long total;
    private String text;
    private String type;
    private Long historyId;
    private Long hotScore;
    private Integer rank;
}}
""")

add_main("application/service/SearchApplicationService.java", f"""
package com.novaplay.module.search.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.*;
import com.novaplay.module.search.domain.event.SearchStatisticsChangedEvent;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.domain.service.HotKeywordDomainService;
import com.novaplay.module.search.domain.service.SearchHistoryDomainService;
import com.novaplay.module.search.domain.service.SearchTagDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
{P}
@RequiredArgsConstructor
public class SearchApplicationService {{
    private final SearchHistoryRepository historyRepository;
    private final SearchHistoryDomainService historyDomainService;
    private final HotKeywordDomainService hotKeywordDomainService;
    private final SearchTagDomainService searchTagDomainService;
    private final SearchCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public void recordSearchHistory(Long userId, String keyword, String searchType) {{
        SearchType type = SearchType.from(searchType);
        LocalDateTime now = LocalDateTime.now(clock);
        historyDomainService.recordOrUpdate(userId, keyword, type, null, now);
        hotKeywordDomainService.increment(keyword, type, 1, now);
        cacheGateway.evictHistory(userId);
        cacheGateway.evictHot();
        eventPublisher.publish(new SearchStatisticsChangedEvent("keyword", keyword, 1, 0));
    }}

    @Transactional(rollbackFor = Exception.class)
    public void clearSearchHistory(Long userId) {{
        historyRepository.deleteAllByUserId(userId);
        cacheGateway.evictHistory(userId);
    }}

    @Transactional(rollbackFor = Exception.class)
    public void deleteSearchHistory(Long userId, Long historyId) {{
        SearchHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new BusinessException(SearchErrorCode.SEARCH_HISTORY_NOT_FOUND));
        historyDomainService.assertOwned(history, userId);
        history.markDeleted();
        historyRepository.deleteById(historyId);
        cacheGateway.evictHistory(userId);
    }}

    @Transactional(rollbackFor = Exception.class)
    public void incrementHotKeyword(String keyword, String searchType, long delta) {{
        hotKeywordDomainService.increment(keyword, SearchType.from(searchType), delta, LocalDateTime.now(clock));
        cacheGateway.evictHot();
    }}

    @Transactional(rollbackFor = Exception.class)
    public Long upsertSearchTag(String tagCode, String tagName, String status) {{
        SearchTagStatus tagStatus = status == null ? SearchTagStatus.ENABLED : SearchTagStatus.valueOf(status);
        return searchTagDomainService.upsert(tagCode, tagName, tagStatus).getId();
    }}

    @Transactional(rollbackFor = Exception.class)
    public void bindSearchTag(Long tagId, String targetType, Long targetId) {{
        searchTagDomainService.bind(tagId, TargetType.from(targetType), targetId, SearchTagSource.MANUAL);
    }}
}}
""")

add_main("application/service/SearchQueryApplicationService.java", f"""
package com.novaplay.module.search.application.service;

import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.assembler.SearchAssembler;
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
import java.util.stream.Collectors;

@Service
{P}
@RequiredArgsConstructor
public class SearchQueryApplicationService {{
    private final SearchDomainService searchDomainService;
    private final SuggestDomainService suggestDomainService;
    private final SearchHistoryRepository historyRepository;
    private final HotKeywordRepository hotKeywordRepository;
    private final SearchCacheGateway cacheGateway;

    public SearchResultDTO globalSearch(GlobalSearchQuery query) {{
        return search(buildCondition(query.getKeyword(), SearchType.GLOBAL, query.getSearchTypes(),
                query.getFilters(), query.getSort(), query.getPage(), query.getSize()));
    }}

    public SearchResultDTO gameSearch(GameSearchQuery query) {{
        return search(buildCondition(query.getKeyword(), SearchType.GAME, List.of("GAME"),
                query.getFilters(), null, query.getPage(), query.getSize()));
    }}

    public SearchResultDTO companionSearch(CompanionSearchQuery query) {{
        return search(buildCondition(query.getKeyword(), SearchType.COMPANION, List.of("COMPANION"),
                query.getFilters(), query.getSort(), query.getPage(), query.getSize()));
    }}

    public SearchResultDTO serviceSearch(ServiceSearchQuery query) {{
        return search(buildCondition(query.getKeyword(), SearchType.SERVICE, List.of("SERVICE"),
                null, null, query.getPage(), query.getSize()));
    }}

    public SearchResultDTO studioSearch(StudioSearchQuery query) {{
        return search(buildCondition(query.getKeyword(), SearchType.STUDIO, List.of("STUDIO"),
                null, null, query.getPage(), query.getSize()));
    }}

    public SearchResultDTO reviewSearch(ReviewSearchQuery query) {{
        return search(buildCondition(query.getKeyword(), SearchType.REVIEW, List.of("REVIEW"),
                null, null, query.getPage(), query.getSize()));
    }}

    public List<SearchSuggestionDTO> suggest(SuggestQuery query) {{
        String prefix = query.getPrefix();
        return cacheGateway.getSuggest(prefix)
                .map(list -> list.stream().map(SearchAssembler::toSuggestionDTO).collect(Collectors.toList()))
                .orElseGet(() -> {{
                    var suggestions = suggestDomainService.suggest(prefix, query.getSearchType(),
                            query.getLimit() == null ? 10 : query.getLimit());
                    cacheGateway.putSuggest(prefix, suggestions);
                    return suggestions.stream().map(SearchAssembler::toSuggestionDTO).collect(Collectors.toList());
                }});
    }}

    public List<HotKeywordDTO> hotKeywords(HotKeywordQuery query) {{
        int limit = query.getLimit() == null ? 10 : query.getLimit();
        SearchType type = SearchType.from(query.getSearchType());
        return hotKeywordRepository.findTopByType(type, limit).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList());
    }}

    public List<SearchHistoryDTO> searchHistory(SearchHistoryQuery query) {{
        int limit = query.getLimit() == null ? 20 : query.getLimit();
        return historyRepository.findByUserId(query.getUserId(), limit).stream()
                .map(SearchAssembler::toHistoryDTO).collect(Collectors.toList());
    }}

    private SearchResultDTO search(SearchCondition condition) {{
        String hash = hashCondition(condition);
        return cacheGateway.getSearchCache(hash)
                .map(SearchAssembler::toResultDTO)
                .orElseGet(() -> {{
                    SearchResult result = searchDomainService.execute(condition);
                    cacheGateway.putSearchCache(hash, result);
                    return SearchAssembler.toResultDTO(result);
                }});
    }}

    private SearchCondition buildCondition(String keyword, SearchType defaultType, List<String> types,
                                           java.util.Map<String, Object> filters, String sort,
                                           Integer page, Integer size) {{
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
    }}

    private String hashCondition(SearchCondition condition) {{
        try {{
            String raw = condition.getKeyword() + condition.getSearchTypes() + condition.getPage() + condition.getSize();
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        }} catch (Exception e) {{
            return String.valueOf(condition.hashCode());
        }}
    }}
}}
""")

add_main("application/service/SearchStatisticsApplicationService.java", f"""
package com.novaplay.module.search.application.service;

import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.assembler.SearchAssembler;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.gateway.StatisticsGateway;
import com.novaplay.module.search.domain.model.SearchStatistics;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
{P}
@RequiredArgsConstructor
public class SearchStatisticsApplicationService {{
    private final StatisticsGateway statisticsGateway;
    private final HotKeywordRepository hotKeywordRepository;

    public KeywordStatisticsDTO getKeywordStatistics(GetKeywordStatisticsQuery query) {{
        return statisticsGateway.get("keyword", query.getKeyword())
                .map(SearchAssembler::toKeywordStatisticsDTO)
                .orElseGet(() -> {{
                    KeywordStatisticsDTO dto = new KeywordStatisticsDTO();
                    dto.setKeyword(query.getKeyword());
                    dto.setSearchCount(0L);
                    dto.setClickCount(0L);
                    dto.setCtr(BigDecimal.ZERO);
                    return dto;
                }});
    }}

    public SearchOverviewDTO getSearchOverview(GetSearchOverviewQuery query) {{
        SearchOverviewDTO dto = new SearchOverviewDTO();
        dto.setTotalSearches(0L);
        dto.setUniqueUsers(0L);
        dto.setTopKeywords(hotKeywordRepository.findTopByType(SearchType.GLOBAL, 10).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList()));
        dto.setByType(new HashMap<>());
        return dto;
    }}

    public List<HotKeywordDTO> getHotKeywordRank(GetHotKeywordRankQuery query) {{
        int limit = query.getLimit() == null ? 10 : query.getLimit();
        return hotKeywordRepository.findTopByType(SearchType.from(query.getSearchType()), limit).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList());
    }}

    public void updateStatistics(String dimension, String key, long searchCount, long clickCount) {{
        BigDecimal ctr = searchCount <= 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(clickCount).divide(BigDecimal.valueOf(searchCount), 4, java.math.RoundingMode.HALF_UP);
        SearchStatistics stats = SearchStatistics.builder()
                .dimension(dimension).key(key).searchCount(searchCount).clickCount(clickCount).ctr(ctr).build();
        statisticsGateway.put(stats);
    }}
}}
""")

add_main("application/service/SearchIndexApplicationService.java", f"""
package com.novaplay.module.search.application.service;

import com.novaplay.framework.es.dto.BulkIndexRequest;
import com.novaplay.framework.es.spi.SearchProvider;
import com.novaplay.module.search.domain.gateway.CompanionIndexGateway;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
{P}
@RequiredArgsConstructor
public class SearchIndexApplicationService {{
    private final SearchProvider searchProvider;
    private final CompanionIndexGateway companionIndexGateway;
    private final SearchCacheGateway cacheGateway;

    public void handleIndexEvent(String eventType, Long bizId, String eventId) {{
        log.info("Handling index event: type={{}}, bizId={{}}, eventId={{}}", eventType, bizId, eventId);
        if (bizId == null) return;
        if (eventType != null && eventType.contains("companion")) {{
            companionIndexGateway.fetchCompanion(bizId).ifPresent(doc -> upsert("companion_index", doc));
        }} else if (eventType != null && eventType.contains("service")) {{
            companionIndexGateway.fetchService(bizId).ifPresent(doc -> upsert("service_index", doc));
        }}
        cacheGateway.evictSearchCache("*");
    }}

    private void upsert(String index, Map<String, Object> doc) {{
        Object bizId = doc.get("bizId");
        BulkIndexRequest.BulkDocument document = BulkIndexRequest.BulkDocument.builder()
                .id(bizId == null ? null : String.valueOf(bizId))
                .source(doc)
                .build();
        BulkIndexRequest request = BulkIndexRequest.builder()
                .index(index)
                .documents(List.of(document))
                .build();
        searchProvider.bulkIndex(request);
    }}
}}
""")

add_main("application/service/SearchAdminApplicationService.java", f"""
package com.novaplay.module.search.application.service;

import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.application.assembler.SearchAssembler;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import com.novaplay.module.search.domain.repository.SearchTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
{P}
@RequiredArgsConstructor
public class SearchAdminApplicationService {{
    private final HotKeywordRepository hotKeywordRepository;
    private final SearchTagRepository searchTagRepository;
    private final SearchApplicationService searchApplicationService;

    public List<HotKeywordDTO> listHotKeywords(String searchType, int limit) {{
        return hotKeywordRepository.findTopByType(SearchType.from(searchType), limit).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList());
    }}

    @Transactional(rollbackFor = Exception.class)
    public void pinHotKeyword(Long id) {{
        HotKeyword keyword = hotKeywordRepository.findById(id).orElseThrow();
        keyword.pin();
        hotKeywordRepository.update(keyword);
    }}

    @Transactional(rollbackFor = Exception.class)
    public void disableHotKeyword(Long id) {{
        HotKeyword keyword = hotKeywordRepository.findById(id).orElseThrow();
        keyword.disable();
        hotKeywordRepository.update(keyword);
    }}

    public Long upsertTag(String tagCode, String tagName, String status) {{
        return searchApplicationService.upsertSearchTag(tagCode, tagName, status);
    }}
}}
""")

exec(open(Path(__file__).with_name("_generate_search_biz_rest3.py"), encoding="utf-8").read())
