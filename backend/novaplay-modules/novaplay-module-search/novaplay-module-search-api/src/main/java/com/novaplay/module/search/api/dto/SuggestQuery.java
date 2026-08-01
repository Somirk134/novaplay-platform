package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class SuggestQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String prefix;
    private String searchType;
    private Integer limit;
}
