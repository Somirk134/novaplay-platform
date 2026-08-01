package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;
import com.novaplay.module.marketing.domain.repository.MarketingStatisticsRepository;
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

@ExtendWith(MockitoExtension.class)
class MarketingStatisticsApplicationServiceTest {
    @Mock MarketingStatisticsRepository statisticsRepository;
    @Mock MarketingCacheGateway cacheGateway;

    MarketingStatisticsApplicationService service;

    @BeforeEach
    void setUp() {
        service = new MarketingStatisticsApplicationService(statisticsRepository, cacheGateway);
    }

    @Test
    void getCouponStatisticsFromRepository() {
        MarketingStatistics stats = MarketingStatistics.of(
                StatisticsDimension.COUPON, "issue:1", "claimed", 10L, LocalDate.now());
        when(statisticsRepository.findByKey(any(), eq("issue:1"), eq("claimed"), any()))
                .thenReturn(Optional.of(stats));
        when(statisticsRepository.findByKey(any(), eq("issue:1"), eq("redeemed"), any()))
                .thenReturn(Optional.empty());
        when(statisticsRepository.findByKey(any(), eq("issue:1"), eq("total_discount"), any()))
                .thenReturn(Optional.empty());
        GetCouponStatisticsQuery query = new GetCouponStatisticsQuery();
        query.setIssueId(1L);
        CouponStatisticsDTO dto = service.getCouponStatistics(query);
        assertEquals(10L, dto.getClaimedCount());
        assertEquals(0L, dto.getRedeemedCount());
    }

    @Test
    void getCouponStatisticsFromCache() {
        MarketingStatistics stats = MarketingStatistics.of(
                StatisticsDimension.COUPON, "issue:2", "claimed", 5L, LocalDate.now());
        when(cacheGateway.getStatistics(StatisticsDimension.COUPON, "issue:2")).thenReturn(Optional.of(stats));
        GetCouponStatisticsQuery query = new GetCouponStatisticsQuery();
        query.setIssueId(2L);
        assertEquals(5L, service.getCouponStatistics(query).getClaimedCount());
    }

    @Test
    void getMembershipAndTaskStatistics() {
        when(statisticsRepository.findByKey(any(), anyString(), anyString(), any())).thenReturn(Optional.empty());
        GetMembershipStatisticsQuery mq = new GetMembershipStatisticsQuery();
        mq.setLevelCode("GOLD");
        assertNotNull(service.getMembershipStatistics(mq));

        GetTaskStatisticsQuery tq = new GetTaskStatisticsQuery();
        tq.setTaskId(5L);
        assertNotNull(service.getTaskStatistics(tq));
    }

    @Test
    void getMarketingOverview() {
        MarketingStatistics claimed = MarketingStatistics.of(
                StatisticsDimension.COUPON, "issue:1", "claimed", 3L, LocalDate.now());
        when(statisticsRepository.findByDimension(StatisticsDimension.COUPON, LocalDate.now()))
                .thenReturn(List.of(claimed));
        when(statisticsRepository.findByKey(any(), anyString(), anyString(), any())).thenReturn(Optional.empty());
        MarketingOverviewDTO overview = service.getMarketingOverview(new GetMarketingOverviewQuery());
        assertEquals(3L, overview.getTotalCouponsClaimed());
    }
}
