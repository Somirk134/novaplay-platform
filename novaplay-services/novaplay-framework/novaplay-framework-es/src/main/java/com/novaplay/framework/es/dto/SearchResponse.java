package com.novaplay.framework.es.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Unified search response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<SearchHit> hits;
    private List<SearchItem> items;
    private long total;
    private long took;
    private Map<String, List<String>> highlights;
    private Map<String, Object> aggregations;

    public static SearchResponse empty() {
        return SearchResponse.builder()
                .hits(Collections.emptyList())
                .items(Collections.emptyList())
                .total(0)
                .took(0)
                .highlights(Collections.emptyMap())
                .aggregations(Collections.emptyMap())
                .build();
    }
}
