package com.novaplay.module.search.api;

import com.novaplay.module.search.api.dto.CompanionSearchQuery;
import com.novaplay.module.search.api.dto.GameSearchQuery;
import com.novaplay.module.search.api.dto.GlobalSearchQuery;
import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.HotKeywordQuery;
import com.novaplay.module.search.api.dto.ReviewSearchQuery;
import com.novaplay.module.search.api.dto.SearchHistoryDTO;
import com.novaplay.module.search.api.dto.SearchHistoryQuery;
import com.novaplay.module.search.api.dto.SearchResultDTO;
import com.novaplay.module.search.api.dto.SearchSuggestionDTO;
import com.novaplay.module.search.api.dto.ServiceSearchQuery;
import com.novaplay.module.search.api.dto.StudioSearchQuery;
import com.novaplay.module.search.api.dto.SuggestQuery;
import java.util.List;

public interface SearchQueryApi {

    SearchResultDTO globalSearch(GlobalSearchQuery query);

    SearchResultDTO gameSearch(GameSearchQuery query);

    SearchResultDTO companionSearch(CompanionSearchQuery query);

    SearchResultDTO serviceSearch(ServiceSearchQuery query);

    SearchResultDTO studioSearch(StudioSearchQuery query);

    SearchResultDTO reviewSearch(ReviewSearchQuery query);

    List<SearchSuggestionDTO> suggest(SuggestQuery query);

    List<HotKeywordDTO> hotKeywords(HotKeywordQuery query);

    List<SearchHistoryDTO> searchHistory(SearchHistoryQuery query);
}
