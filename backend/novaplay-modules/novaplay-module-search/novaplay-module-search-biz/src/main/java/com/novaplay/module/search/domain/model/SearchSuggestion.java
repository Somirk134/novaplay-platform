package com.novaplay.module.search.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SearchSuggestion {
    private String text;
    private String type;
    private double score;
    private String highlight;
}
