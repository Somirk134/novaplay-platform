package com.novaplay.module.marketing.infrastructure.api;

import com.novaplay.module.marketing.api.MarketingStatisticsApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingStatisticsApiImpl implements MarketingStatisticsApi {
    private final MarketingStatisticsApplicationService statisticsService;

    @Override public CouponStatisticsDTO getCouponStatistics(GetCouponStatisticsQuery query) { return statisticsService.getCouponStatistics(query); }
    @Override public MembershipStatisticsDTO getMembershipStatistics(GetMembershipStatisticsQuery query) { return statisticsService.getMembershipStatistics(query); }
    @Override public TaskStatisticsDTO getTaskStatistics(GetTaskStatisticsQuery query) { return statisticsService.getTaskStatistics(query); }
    @Override public MarketingOverviewDTO getMarketingOverview(GetMarketingOverviewQuery query) { return statisticsService.getMarketingOverview(query); }
}
