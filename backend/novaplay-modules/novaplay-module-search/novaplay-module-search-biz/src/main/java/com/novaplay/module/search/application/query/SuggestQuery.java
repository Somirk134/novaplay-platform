package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class SuggestQuery {
    private String prefix;
    private String searchType;
    private Integer limit;
}
