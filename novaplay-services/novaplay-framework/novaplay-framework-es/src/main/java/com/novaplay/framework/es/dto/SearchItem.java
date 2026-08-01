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
 * Domain-friendly search result item.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String type;
    private String title;
    private Double score;
    private Map<String, Object> source;
    private Map<String, List<String>> highlight;
}
