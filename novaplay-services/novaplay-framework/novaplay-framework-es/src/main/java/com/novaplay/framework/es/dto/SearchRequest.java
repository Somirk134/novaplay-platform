package com.novaplay.framework.es.dto;

import com.novaplay.common.constant.CommonConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Unified search request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String index;
    private String keyword;
    private List<String> searchTypes;
    private Map<String, Object> filters;
    @Builder.Default
    private int pageNum = CommonConstants.DEFAULT_PAGE_NUM;
    @Builder.Default
    private int pageSize = CommonConstants.DEFAULT_PAGE_SIZE;
    private Map<String, String> sort;
    private List<String> highlightFields;
    private String routing;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
