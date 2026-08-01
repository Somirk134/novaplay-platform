package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class ReviewSearchQuery {
    private String keyword;
    private Long companionId;
    private Integer page;
    private Integer size;
}
