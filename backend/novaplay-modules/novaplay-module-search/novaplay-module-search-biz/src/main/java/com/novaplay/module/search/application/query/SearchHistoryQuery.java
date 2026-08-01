package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class SearchHistoryQuery {
    private Long userId;
    private Integer limit;
}
