package com.novaplay.module.search.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.search.api.SearchApi;
import com.novaplay.module.search.api.SearchQueryApi;
import com.novaplay.module.search.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchController {
    private final SearchApi searchApi;
    private final SearchQueryApi searchQueryApi;

    @GetMapping
    public Result<SearchResultDTO> search(GlobalSearchQuery query) {
        return Result.success(searchQueryApi.globalSearch(query));
    }

    @GetMapping("/global")
    public Result<SearchResultDTO> global(GlobalSearchQuery query) {
        return Result.success(searchQueryApi.globalSearch(query));
    }

    @GetMapping("/game")
    public Result<SearchResultDTO> game(GameSearchQuery query) {
        return Result.success(searchQueryApi.gameSearch(query));
    }

    @GetMapping("/companion")
    public Result<SearchResultDTO> companion(CompanionSearchQuery query) {
        return Result.success(searchQueryApi.companionSearch(query));
    }

    @GetMapping("/service")
    public Result<SearchResultDTO> service(ServiceSearchQuery query) {
        return Result.success(searchQueryApi.serviceSearch(query));
    }

    @GetMapping("/studio")
    public Result<SearchResultDTO> studio(StudioSearchQuery query) {
        return Result.success(searchQueryApi.studioSearch(query));
    }

    @GetMapping("/review")
    public Result<SearchResultDTO> review(ReviewSearchQuery query) {
        return Result.success(searchQueryApi.reviewSearch(query));
    }

    @GetMapping("/suggest")
    public Result<List<SearchSuggestionDTO>> suggest(SuggestQuery query) {
        return Result.success(searchQueryApi.suggest(query));
    }

    @GetMapping("/hot")
    public Result<List<HotKeywordDTO>> hot(HotKeywordQuery query) {
        return Result.success(searchQueryApi.hotKeywords(query));
    }

    @GetMapping("/history")
    public Result<List<SearchHistoryDTO>> history(SearchHistoryQuery query) {
        return Result.success(searchQueryApi.searchHistory(query));
    }

    @DeleteMapping("/history")
    public Result<Void> clearHistory(@RequestParam Long userId) {
        ClearSearchHistoryCommand cmd = new ClearSearchHistoryCommand();
        cmd.setUserId(userId);
        searchApi.clearSearchHistory(cmd);
        return Result.success();
    }

    @DeleteMapping("/history/{historyId}")
    public Result<Void> deleteHistory(@PathVariable Long historyId, @RequestParam Long userId) {
        DeleteSearchHistoryCommand cmd = new DeleteSearchHistoryCommand();
        cmd.setUserId(userId);
        cmd.setHistoryId(historyId);
        searchApi.deleteSearchHistory(cmd);
        return Result.success();
    }
}
