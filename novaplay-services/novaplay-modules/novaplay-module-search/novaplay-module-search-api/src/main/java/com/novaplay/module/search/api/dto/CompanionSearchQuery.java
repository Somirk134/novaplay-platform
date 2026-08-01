package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
public class CompanionSearchQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String keyword;
    private Long gameId;
    private Map<String, Object> filters;
    private String sort;
    private Integer page;
    private Integer size;
}
