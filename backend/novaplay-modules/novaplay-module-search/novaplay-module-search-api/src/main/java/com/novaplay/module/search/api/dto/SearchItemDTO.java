package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class SearchItemDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String docType;
    private Long bizId;
    private String title;
    private String subtitle;
    private String summary;
    private String coverUrl;
    private Double score;
    private BigDecimal price;
    private List<String> tags;
    private Map<String, List<String>> highlight;
}
