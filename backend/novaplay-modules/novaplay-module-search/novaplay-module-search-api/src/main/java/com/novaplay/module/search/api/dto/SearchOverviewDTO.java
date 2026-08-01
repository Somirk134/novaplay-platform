package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class SearchOverviewDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long totalSearches;
    private Long uniqueUsers;
    private List<HotKeywordDTO> topKeywords;
    private Map<String, Long> byType;
}
