package com.novaplay.framework.es.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * Update document request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String index;
    private String id;
    private Map<String, Object> document;
    @Builder.Default
    private boolean upsert = false;
    private String routing;
}
