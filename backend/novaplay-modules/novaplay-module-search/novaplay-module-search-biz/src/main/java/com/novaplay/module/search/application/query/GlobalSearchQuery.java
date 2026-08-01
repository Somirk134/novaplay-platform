package com.novaplay.module.search.application.query;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class GlobalSearchQuery {
    private String keyword;
    private List<String> searchTypes;
    private Map<String, Object> filters;
    private String sort;
    private Integer page;
    private Integer size;
}
