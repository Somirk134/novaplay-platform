package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
public class GameSearchQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String keyword;
    private Map<String, Object> filters;
    private Integer page;
    private Integer size;
}
