package com.novaplay.module.search.api;

import com.novaplay.module.search.api.dto.GetHotKeywordRankQuery;
import com.novaplay.module.search.api.dto.GetKeywordStatisticsQuery;
import com.novaplay.module.search.api.dto.GetSearchOverviewQuery;
import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.KeywordStatisticsDTO;
import com.novaplay.module.search.api.dto.SearchOverviewDTO;
import java.util.List;

public interface SearchStatisticsApi {

    KeywordStatisticsDTO getKeywordStatistics(GetKeywordStatisticsQuery query);

    SearchOverviewDTO getSearchOverview(GetSearchOverviewQuery query);

    List<HotKeywordDTO> getHotKeywordRank(GetHotKeywordRankQuery query);
}
