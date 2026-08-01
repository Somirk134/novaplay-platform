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
 * Bulk index request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkIndexRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String index;
    private List<BulkDocument> documents;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkDocument implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        private String id;
        private Map<String, Object> source;
        private String routing;
    }
}
