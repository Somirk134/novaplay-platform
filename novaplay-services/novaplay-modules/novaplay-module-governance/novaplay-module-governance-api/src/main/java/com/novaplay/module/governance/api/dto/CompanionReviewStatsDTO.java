package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class CompanionReviewStatsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long companionId;
    private BigDecimal avgRating;
    private Long reviewCount;
    private BigDecimal goodRate;
    private Map<String, BigDecimal> dimensionAvgs;
    private LocalDateTime lastReviewAt;
}
