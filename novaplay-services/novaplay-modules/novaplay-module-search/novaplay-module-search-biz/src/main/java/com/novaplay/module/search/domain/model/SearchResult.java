package com.novaplay.module.search.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.util.List;
import java.util.Map;

@Getter
@Builder
public class SearchResult {
    private long total;
    private long took;
    private int page;
    private int size;
    private List<SearchResultItem> items;
    private Map<String, Object> aggregations;

    @Getter
    @Builder
    public static class SearchResultItem {
        private String docType;
        private Long bizId;
        private String title;
        private String subtitle;
        private String summary;
        private String coverUrl;
        private Double score;
        private Long price;
        private List<String> tags;
        private Map<String, List<String>> highlight;
    }
}
