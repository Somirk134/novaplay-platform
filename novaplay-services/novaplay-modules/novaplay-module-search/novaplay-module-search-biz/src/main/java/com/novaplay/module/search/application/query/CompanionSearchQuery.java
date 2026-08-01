package com.novaplay.module.search.application.query;

import lombok.Data;
import java.util.Map;

@Data
public class CompanionSearchQuery {
    private String keyword;
    private Long gameId;
    private Map<String, Object> filters;
    private String sort;
    private Integer page;
    private Integer size;
}
