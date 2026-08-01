package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StudioReviewStatsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long studioId;
    private BigDecimal avgRating;
    private Long reviewCount;
    private BigDecimal goodRate;
    private LocalDateTime lastReviewAt;
}
