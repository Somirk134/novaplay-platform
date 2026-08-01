package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class GlobalSearchQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String keyword;
    private List<String> searchTypes;
    private Map<String, Object> filters;
    private String sort;
    private Integer page;
    private Integer size;
}
