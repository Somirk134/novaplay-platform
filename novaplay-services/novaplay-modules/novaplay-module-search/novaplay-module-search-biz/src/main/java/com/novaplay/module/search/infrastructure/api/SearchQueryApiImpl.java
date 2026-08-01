package com.novaplay.module.search.infrastructure.api;

import com.novaplay.module.search.api.SearchQueryApi;
import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.assembler.SearchCommandAssembler;
import com.novaplay.module.search.application.service.SearchQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchQueryApiImpl implements SearchQueryApi {
    private final SearchQueryApplicationService queryService;

    @Override
    public SearchResultDTO globalSearch(GlobalSearchQuery query) {
        return queryService.globalSearch(SearchCommandAssembler.toGlobal(query));
    }

    @Override
    public SearchResultDTO gameSearch(GameSearchQuery query) {
        return queryService.gameSearch(SearchCommandAssembler.toGame(query));
    }

    @Override
    public SearchResultDTO companionSearch(CompanionSearchQuery query) {
        return queryService.companionSearch(SearchCommandAssembler.toCompanion(query));
    }

    @Override
    public SearchResultDTO serviceSearch(ServiceSearchQuery query) {
        return queryService.serviceSearch(SearchCommandAssembler.toService(query));
    }

    @Override
    public SearchResultDTO studioSearch(StudioSearchQuery query) {
        return queryService.studioSearch(SearchCommandAssembler.toStudio(query));
    }

    @Override
    public SearchResultDTO reviewSearch(ReviewSearchQuery query) {
        return queryService.reviewSearch(SearchCommandAssembler.toReview(query));
    }

    @Override
    public List<SearchSuggestionDTO> suggest(SuggestQuery query) {
        return queryService.suggest(SearchCommandAssembler.toSuggest(query));
    }

    @Override
    public List<HotKeywordDTO> hotKeywords(HotKeywordQuery query) {
        return queryService.hotKeywords(SearchCommandAssembler.toHot(query));
    }

    @Override
    public List<SearchHistoryDTO> searchHistory(SearchHistoryQuery query) {
        return queryService.searchHistory(SearchCommandAssembler.toHistory(query));
    }
}
