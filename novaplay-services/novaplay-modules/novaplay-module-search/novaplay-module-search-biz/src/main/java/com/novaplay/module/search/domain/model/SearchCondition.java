package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.enums.SortType;
import lombok.Builder;
import lombok.Getter;
import java.util.List;
import java.util.Map;

@Getter
@Builder
public class SearchCondition {
    private String keyword;
    private List<SearchType> searchTypes;
    private Map<String, Object> filters;
    private SortType sortType;
    private int page;
    private int size;
}
