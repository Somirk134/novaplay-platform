package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class SearchSuggestionDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String text;
    private String type;
    private Double score;
    private String highlight;
}
