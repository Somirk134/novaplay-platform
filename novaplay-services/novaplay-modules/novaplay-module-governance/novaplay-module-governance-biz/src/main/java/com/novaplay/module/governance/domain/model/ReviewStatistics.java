package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class ReviewStatistics {
    private String targetType;
    private Long targetId;
    private BigDecimal avgRating;
    private long reviewCount;
    private BigDecimal goodRate;
    private Map<String, BigDecimal> dimensionAvgs;
    private LocalDateTime lastReviewAt;
}
