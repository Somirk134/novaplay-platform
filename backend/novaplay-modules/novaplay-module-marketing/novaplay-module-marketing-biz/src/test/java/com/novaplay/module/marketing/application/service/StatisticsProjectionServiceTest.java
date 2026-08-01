package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;
import com.novaplay.module.marketing.domain.repository.MarketingStatisticsRepository;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class StatisticsProjectionServiceTest {
    @Mock MarketingStatisticsRepository statisticsRepository;
    @Mock MarketingCacheGateway cacheGateway;
    @Mock OutboxRepository outboxRepository;

    StatisticsProjectionService projectionService;
    OutboxApplicationService outboxService;

    @BeforeEach
    void setUp() {
        outboxService = new OutboxApplicationService(outboxRepository);
        lenient().when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        projectionService = new StatisticsProjectionService(statisticsRepository, cacheGateway, outboxService);
    }

    @Test
    void incrementExistingMetric() {
        MarketingStatistics stats = MarketingStatistics.of(
                StatisticsDimension.COUPON, "issue:1", "claimed", 5L, LocalDate.now());
        when(statisticsRepository.findByKey(any(), anyString(), anyString(), any())).thenReturn(Optional.of(stats));
        projectionService.increment(StatisticsDimension.COUPON, "issue:1", "claimed", 2);
        verify(statisticsRepository).update(stats);
        verify(cacheGateway).evictStatistics(StatisticsDimension.COUPON, "issue:1");
        verify(outboxRepository).save(argThat(e -> MarketingEventTopics.STATISTICS_CHANGED.equals(e.getRoutingKey())));
    }

    @Test
    void incrementCreatesNewMetric() {
        when(statisticsRepository.findByKey(any(), anyString(), anyString(), any())).thenReturn(Optional.empty());
        when(statisticsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        projectionService.increment(StatisticsDimension.TASK, "5", "completed", 1);
        verify(statisticsRepository).save(any());
        verify(statisticsRepository).update(any());
    }

    @Test
    void skipZeroDelta() {
        projectionService.increment(StatisticsDimension.COUPON, "k", "claimed", 0);
        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void sumHelpers() {
        MarketingStatistics stats = MarketingStatistics.of(
                StatisticsDimension.COUPON, "issue:1", "claimed", 3L, LocalDate.now());
        when(statisticsRepository.findByKey(StatisticsDimension.COUPON, "issue:1", "claimed", LocalDate.now()))
                .thenReturn(Optional.of(stats));
        when(statisticsRepository.findByDimension(StatisticsDimension.COUPON, LocalDate.now()))
                .thenReturn(List.of(stats));
        assertEquals(3L, projectionService.sumMetric(StatisticsDimension.COUPON, "issue:1", "claimed", LocalDate.now()));
        assertEquals(3L, projectionService.sumMetricsByPrefix(StatisticsDimension.COUPON, "claimed", LocalDate.now()));
    }
}
