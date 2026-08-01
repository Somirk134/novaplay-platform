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
