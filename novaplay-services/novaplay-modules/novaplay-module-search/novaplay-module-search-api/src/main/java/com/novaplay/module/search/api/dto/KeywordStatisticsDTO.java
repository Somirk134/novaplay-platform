package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class KeywordStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String keyword;
    private Long searchCount;
    private Long clickCount;
    private BigDecimal ctr;
    private List<TrendPoint> trend;

    @Data
    public static class TrendPoint implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
        private LocalDate date;
        private Long searchCount;
        private Long clickCount;
    }
}
