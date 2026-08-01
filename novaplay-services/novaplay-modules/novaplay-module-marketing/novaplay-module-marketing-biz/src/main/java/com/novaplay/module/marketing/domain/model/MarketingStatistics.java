package com.novaplay.module.marketing.domain.model;

import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MarketingStatistics {
    private Long id;
    private StatisticsDimension statDimension;
    private String statKey;
    private String metricCode;
    private long metricValue;
    private LocalDate statDate;

    public static MarketingStatistics of(StatisticsDimension dimension, String statKey,
                                       String metricCode, long metricValue, LocalDate statDate) {
        return MarketingStatistics.builder()
                .statDimension(dimension)
                .statKey(statKey)
                .metricCode(metricCode)
                .metricValue(metricValue)
                .statDate(statDate)
                .build();
    }

    public void updateMetric(long value) {
        metricValue = value;
    }

    public void increment(long delta) {
        metricValue += delta;
    }
}
