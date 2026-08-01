package com.novaplay.module.search.application.query;

import lombok.Data;

@Data
public class ServiceSearchQuery {
    private String keyword;
    private Long gameId;
    private Integer page;
    private Integer size;
}
