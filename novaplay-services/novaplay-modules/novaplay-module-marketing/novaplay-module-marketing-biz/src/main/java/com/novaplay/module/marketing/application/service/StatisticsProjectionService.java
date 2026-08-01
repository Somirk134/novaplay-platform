package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;
import com.novaplay.module.marketing.domain.repository.MarketingStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class StatisticsProjectionService {
    private static final String AGGREGATE_STATISTICS = "MarketingStatistics";

    private final MarketingStatisticsRepository statisticsRepository;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;

    @Transactional(rollbackFor = Exception.class)
    public void increment(StatisticsDimension dimension, String statKey, String metricCode, long delta) {
        if (delta == 0) {
            return;
        }
        LocalDate statDate = LocalDate.now();
        MarketingStatistics stats = statisticsRepository
                .findByKey(dimension, statKey, metricCode, statDate)
                .orElseGet(() -> statisticsRepository.save(
                        MarketingStatistics.of(dimension, statKey, metricCode, 0L, statDate)));
        stats.increment(delta);
        statisticsRepository.update(stats);
        cacheGateway.evictStatistics(dimension, statKey);

        Map<String, Object> payload = new HashMap<>();
        payload.put("dimension", dimension.name());
        payload.put("statKey", statKey);
        payload.put("metricCode", metricCode);
        payload.put("delta", delta);
        payload.put("metricValue", stats.getMetricValue());
        payload.put("statDate", statDate);
        payload.put("timestamp", java.time.LocalDateTime.now());
        outboxService.enqueue("StatisticsChanged", MarketingEventTopics.STATISTICS_CHANGED,
                AGGREGATE_STATISTICS, dimension.name() + ":" + statKey + ":" + metricCode, payload);
    }

    public long sumMetric(StatisticsDimension dimension, String statKey, String metricCode, LocalDate statDate) {
        return statisticsRepository.findByKey(dimension, statKey, metricCode, statDate)
                .map(MarketingStatistics::getMetricValue)
                .orElse(0L);
    }

    public long sumMetricsByPrefix(StatisticsDimension dimension, String metricCode, LocalDate statDate) {
        return statisticsRepository.findByDimension(dimension, statDate).stream()
                .filter(s -> metricCode.equals(s.getMetricCode()))
                .mapToLong(MarketingStatistics::getMetricValue)
                .sum();
    }
}
