package com.novaplay.module.studio.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class StudioStatisticsDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long studioId;
    private Long orderCount;
    private Long totalAmount;
    private BigDecimal completionRate;
    private Integer memberCount;
    private Integer onlineCount;
    private BigDecimal avgRating;
    private Integer favoriteCount;
    private Integer followCount;
}
