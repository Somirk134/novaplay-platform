package com.novaplay.module.search.infrastructure.api;

import com.novaplay.module.search.api.SearchStatisticsApi;
import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.assembler.SearchCommandAssembler;
import com.novaplay.module.search.application.service.SearchStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchStatisticsApiImpl implements SearchStatisticsApi {
    private final SearchStatisticsApplicationService statisticsService;

    @Override
    public KeywordStatisticsDTO getKeywordStatistics(GetKeywordStatisticsQuery query) {
        return statisticsService.getKeywordStatistics(SearchCommandAssembler.toKeywordStats(query));
    }

    @Override
    public SearchOverviewDTO getSearchOverview(GetSearchOverviewQuery query) {
        return statisticsService.getSearchOverview(SearchCommandAssembler.toOverview(query));
    }

    @Override
    public List<HotKeywordDTO> getHotKeywordRank(GetHotKeywordRankQuery query) {
        return statisticsService.getHotKeywordRank(SearchCommandAssembler.toHotRank(query));
    }
}
