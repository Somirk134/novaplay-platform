package com.novaplay.module.search.application.assembler;

import com.novaplay.module.search.application.command.*;
import com.novaplay.module.search.application.query.*;

public final class SearchCommandAssembler {
    private SearchCommandAssembler() {
    }

    public static RecordSearchHistoryCommand toRecordHistory(
            com.novaplay.module.search.api.dto.RecordSearchHistoryCommand src) {
        RecordSearchHistoryCommand cmd = new RecordSearchHistoryCommand();
        cmd.setUserId(src.getUserId());
        cmd.setKeyword(src.getKeyword());
        cmd.setSearchType(src.getSearchType());
        return cmd;
    }

    public static ClearSearchHistoryCommand toClearHistory(
            com.novaplay.module.search.api.dto.ClearSearchHistoryCommand src) {
        ClearSearchHistoryCommand cmd = new ClearSearchHistoryCommand();
        cmd.setUserId(src.getUserId());
        return cmd;
    }

    public static DeleteSearchHistoryCommand toDeleteHistory(
            com.novaplay.module.search.api.dto.DeleteSearchHistoryCommand src) {
        DeleteSearchHistoryCommand cmd = new DeleteSearchHistoryCommand();
        cmd.setUserId(src.getUserId());
        cmd.setHistoryId(src.getHistoryId());
        return cmd;
    }

    public static IncrementHotKeywordCommand toIncrementHot(
            com.novaplay.module.search.api.dto.IncrementHotKeywordCommand src) {
        IncrementHotKeywordCommand cmd = new IncrementHotKeywordCommand();
        cmd.setKeyword(src.getKeyword());
        cmd.setDelta(src.getDelta() == null ? null : src.getDelta().longValue());
        cmd.setSearchType("GLOBAL");
        return cmd;
    }

    public static UpsertSearchTagCommand toUpsertTag(
            com.novaplay.module.search.api.dto.UpsertSearchTagCommand src) {
        UpsertSearchTagCommand cmd = new UpsertSearchTagCommand();
        cmd.setTagCode(src.getTagCode());
        cmd.setTagName(src.getTagName());
        cmd.setStatus(src.getStatus());
        return cmd;
    }

    public static BindSearchTagCommand toBindTag(
            com.novaplay.module.search.api.dto.BindSearchTagCommand src) {
        BindSearchTagCommand cmd = new BindSearchTagCommand();
        cmd.setTagId(src.getTagId());
        cmd.setTargetType(src.getTargetType());
        cmd.setTargetId(src.getTargetId());
        return cmd;
    }

    public static GlobalSearchQuery toGlobal(com.novaplay.module.search.api.dto.GlobalSearchQuery src) {
        GlobalSearchQuery q = new GlobalSearchQuery();
        q.setKeyword(src.getKeyword());
        q.setSearchTypes(src.getSearchTypes());
        q.setFilters(src.getFilters());
        q.setSort(src.getSort());
        q.setPage(src.getPage());
        q.setSize(src.getSize());
        return q;
    }

    public static GameSearchQuery toGame(com.novaplay.module.search.api.dto.GameSearchQuery src) {
        GameSearchQuery q = new GameSearchQuery();
        q.setKeyword(src.getKeyword());
        q.setFilters(src.getFilters());
        q.setPage(src.getPage());
        q.setSize(src.getSize());
        return q;
    }

    public static CompanionSearchQuery toCompanion(com.novaplay.module.search.api.dto.CompanionSearchQuery src) {
        CompanionSearchQuery q = new CompanionSearchQuery();
        q.setKeyword(src.getKeyword());
        q.setGameId(src.getGameId());
        q.setFilters(src.getFilters());
        q.setSort(src.getSort());
        q.setPage(src.getPage());
        q.setSize(src.getSize());
        return q;
    }

    public static ServiceSearchQuery toService(com.novaplay.module.search.api.dto.ServiceSearchQuery src) {
        ServiceSearchQuery q = new ServiceSearchQuery();
        q.setKeyword(src.getKeyword());
        q.setGameId(src.getGameId());
        q.setPage(src.getPage());
        q.setSize(src.getSize());
        return q;
    }

    public static StudioSearchQuery toStudio(com.novaplay.module.search.api.dto.StudioSearchQuery src) {
        StudioSearchQuery q = new StudioSearchQuery();
        q.setKeyword(src.getKeyword());
        q.setPage(src.getPage());
        q.setSize(src.getSize());
        return q;
    }

    public static ReviewSearchQuery toReview(com.novaplay.module.search.api.dto.ReviewSearchQuery src) {
        ReviewSearchQuery q = new ReviewSearchQuery();
        q.setKeyword(src.getKeyword());
        q.setCompanionId(src.getCompanionId());
        q.setPage(src.getPage());
        q.setSize(src.getSize());
        return q;
    }

    public static SuggestQuery toSuggest(com.novaplay.module.search.api.dto.SuggestQuery src) {
        SuggestQuery q = new SuggestQuery();
        q.setPrefix(src.getPrefix());
        q.setSearchType(src.getSearchType());
        q.setLimit(src.getLimit());
        return q;
    }

    public static HotKeywordQuery toHot(com.novaplay.module.search.api.dto.HotKeywordQuery src) {
        HotKeywordQuery q = new HotKeywordQuery();
        q.setLimit(src.getLimit());
        q.setSearchType(src.getSearchType());
        return q;
    }

    public static SearchHistoryQuery toHistory(com.novaplay.module.search.api.dto.SearchHistoryQuery src) {
        SearchHistoryQuery q = new SearchHistoryQuery();
        q.setUserId(src.getUserId());
        q.setLimit(src.getLimit());
        return q;
    }

    public static GetKeywordStatisticsQuery toKeywordStats(
            com.novaplay.module.search.api.dto.GetKeywordStatisticsQuery src) {
        GetKeywordStatisticsQuery q = new GetKeywordStatisticsQuery();
        q.setKeyword(src.getKeyword());
        if (src.getDateRange() != null) {
            q.setStartDate(src.getDateRange().getStartDate() == null ? null : src.getDateRange().getStartDate().toString());
            q.setEndDate(src.getDateRange().getEndDate() == null ? null : src.getDateRange().getEndDate().toString());
        }
        return q;
    }

    public static GetSearchOverviewQuery toOverview(
            com.novaplay.module.search.api.dto.GetSearchOverviewQuery src) {
        GetSearchOverviewQuery q = new GetSearchOverviewQuery();
        if (src.getDateRange() != null) {
            q.setStartDate(src.getDateRange().getStartDate() == null ? null : src.getDateRange().getStartDate().toString());
            q.setEndDate(src.getDateRange().getEndDate() == null ? null : src.getDateRange().getEndDate().toString());
        }
        return q;
    }

    public static GetHotKeywordRankQuery toHotRank(
            com.novaplay.module.search.api.dto.GetHotKeywordRankQuery src) {
        GetHotKeywordRankQuery q = new GetHotKeywordRankQuery();
        q.setLimit(src.getLimit());
        q.setSearchType(src.getSearchType());
        return q;
    }
}
