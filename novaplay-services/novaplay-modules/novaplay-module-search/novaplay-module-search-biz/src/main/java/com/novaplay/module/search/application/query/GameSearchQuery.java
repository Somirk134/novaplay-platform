package com.novaplay.module.search.application.query;

import lombok.Data;
import java.util.Map;

@Data
public class GameSearchQuery {
    private String keyword;
    private Map<String, Object> filters;
    private Integer page;
    private Integer size;
}
