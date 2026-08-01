package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class GetHotKeywordRankQuery {
    private Integer limit;
    private String searchType;
}
