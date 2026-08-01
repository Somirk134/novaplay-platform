package com.novaplay.framework.es.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Raw Elasticsearch hit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchHit implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String index;
    private Double score;
    private Map<String, Object> source;
    private Map<String, List<String>> highlight;
}
