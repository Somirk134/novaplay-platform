package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class SearchResultDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long total;
    private Long took;
    private Integer page;
    private Integer size;
    private List<SearchItemDTO> items;
    private Map<String, Object> aggregations;
}
