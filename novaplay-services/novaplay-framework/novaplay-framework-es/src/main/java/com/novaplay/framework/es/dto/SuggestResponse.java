package com.novaplay.framework.es.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * Suggest / autocomplete response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuggestResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<SearchItem> suggestions;

    public static SuggestResponse empty() {
        return SuggestResponse.builder()
                .suggestions(Collections.emptyList())
                .build();
    }
}
