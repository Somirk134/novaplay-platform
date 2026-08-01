package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MarketingStatisticsRepository {

    Optional<MarketingStatistics> findByKey(StatisticsDimension dimension, String statKey,
                                            String metricCode, LocalDate statDate);

    List<MarketingStatistics> findByDimension(StatisticsDimension dimension, LocalDate statDate);

    MarketingStatistics save(MarketingStatistics statistics);

    void update(MarketingStatistics statistics);
}
