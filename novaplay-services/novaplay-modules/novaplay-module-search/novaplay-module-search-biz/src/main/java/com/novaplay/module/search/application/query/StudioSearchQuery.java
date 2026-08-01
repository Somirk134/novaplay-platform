package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class StudioSearchQuery {
    private String keyword;
    private Integer page;
    private Integer size;
}
