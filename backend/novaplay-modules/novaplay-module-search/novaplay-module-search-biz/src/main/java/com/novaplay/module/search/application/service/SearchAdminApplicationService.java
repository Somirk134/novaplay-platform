package com.novaplay.module.search.application.service;

import com.novaplay.framework.es.spi.SearchProvider;
import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.SearchOverviewDTO;
import com.novaplay.module.search.application.assembler.SearchAssembler;
import com.novaplay.module.search.application.command.DisableHotKeywordCommand;
import com.novaplay.module.search.application.command.PinHotKeywordCommand;
import com.novaplay.module.search.application.command.RebuildSearchIndexCommand;
import com.novaplay.module.search.application.command.UpsertSearchTagCommand;
import com.novaplay.module.search.application.query.GetSearchOverviewQuery;
import com.novaplay.module.search.application.query.HotKeywordQuery;
import com.novaplay.module.search.application.query.SearchIndexStatusQuery;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.SearchTag;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import com.novaplay.module.search.domain.repository.SearchTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchAdminApplicationService {
    private static final List<String> INDEXES = List.of(
            "global_index", "game_index", "companion_index",
            "service_index", "studio_index", "review_index");

    private final HotKeywordRepository hotKeywordRepository;
    private final SearchTagRepository searchTagRepository;
    private final SearchApplicationService searchApplicationService;
    private final SearchStatisticsApplicationService statisticsApplicationService;
    private final SearchProvider searchProvider;
    private final SearchCacheGateway cacheGateway;

    public List<HotKeywordDTO> listHotKeywords(HotKeywordQuery query) {
        int limit = query.getLimit() == null ? 20 : query.getLimit();
        return hotKeywordRepository.findTopByType(SearchType.from(query.getSearchType()), limit).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void pinHotKeyword(PinHotKeywordCommand command) {
        HotKeyword keyword = hotKeywordRepository.findById(command.getHotKeywordId()).orElseThrow();
        keyword.pin();
        hotKeywordRepository.update(keyword);
        cacheGateway.evictHot();
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableHotKeyword(DisableHotKeywordCommand command) {
        HotKeyword keyword = hotKeywordRepository.findById(command.getHotKeywordId()).orElseThrow();
        keyword.disable();
        hotKeywordRepository.update(keyword);
        cacheGateway.evictHot();
    }

    public Long upsertTag(UpsertSearchTagCommand command) {
        return searchApplicationService.upsertSearchTag(command);
    }

    public List<SearchTag> listTags() {
        return searchTagRepository.findEnabled();
    }

    public SearchOverviewDTO statistics(GetSearchOverviewQuery query) {
        return statisticsApplicationService.getSearchOverview(query);
    }

    public void rebuildIndex(RebuildSearchIndexCommand command) {
        String index = command.getIndexName() == null || command.getIndexName().isBlank()
                ? "global_index" : command.getIndexName();
        if (!searchProvider.indexExists(index)) {
            // No-op create via provider health check path; rebuild clears query cache.
        }
        cacheGateway.evictSearchCache("*");
    }

    public Map<String, Object> indexStatus(SearchIndexStatusQuery query) {
        Map<String, Object> status = new HashMap<>();
        List<String> targets = query.getIndexName() == null || query.getIndexName().isBlank()
                ? INDEXES : List.of(query.getIndexName());
        for (String index : targets) {
            status.put(index, Map.of("exists", searchProvider.indexExists(index)));
        }
        return status;
    }
}
