package com.novaplay.module.search.application.service;

import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.KeywordStatisticsDTO;
import com.novaplay.module.search.api.dto.SearchOverviewDTO;
import com.novaplay.module.search.application.assembler.SearchAssembler;
import com.novaplay.module.search.application.query.GetHotKeywordRankQuery;
import com.novaplay.module.search.application.query.GetKeywordStatisticsQuery;
import com.novaplay.module.search.application.query.GetSearchOverviewQuery;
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
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchStatisticsApplicationService {
    private final StatisticsGateway statisticsGateway;
    private final HotKeywordRepository hotKeywordRepository;

    public KeywordStatisticsDTO getKeywordStatistics(GetKeywordStatisticsQuery query) {
        return statisticsGateway.get("keyword", query.getKeyword())
                .map(SearchAssembler::toKeywordStatisticsDTO)
                .orElseGet(() -> {
                    KeywordStatisticsDTO dto = new KeywordStatisticsDTO();
                    dto.setKeyword(query.getKeyword());
                    dto.setSearchCount(0L);
                    dto.setClickCount(0L);
                    dto.setCtr(BigDecimal.ZERO);
                    return dto;
                });
    }

    public SearchOverviewDTO getSearchOverview(GetSearchOverviewQuery query) {
        SearchOverviewDTO dto = new SearchOverviewDTO();
        dto.setTotalSearches(0L);
        dto.setUniqueUsers(0L);
        dto.setTopKeywords(hotKeywordRepository.findTopByType(SearchType.GLOBAL, 10).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList()));
        dto.setByType(new HashMap<>());
        return dto;
    }

    public List<HotKeywordDTO> getHotKeywordRank(GetHotKeywordRankQuery query) {
        int limit = query.getLimit() == null ? 10 : query.getLimit();
        return hotKeywordRepository.findTopByType(SearchType.from(query.getSearchType()), limit).stream()
                .map(SearchAssembler::toHotKeywordDTO).collect(Collectors.toList());
    }

    public void updateStatistics(String dimension, String key, long searchCount, long clickCount) {
        BigDecimal ctr = searchCount <= 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(clickCount).divide(BigDecimal.valueOf(searchCount), 4, java.math.RoundingMode.HALF_UP);
        SearchStatistics stats = SearchStatistics.builder()
                .dimension(dimension).key(key).searchCount(searchCount).clickCount(clickCount).ctr(ctr).build();
        statisticsGateway.put(stats);
    }
}
