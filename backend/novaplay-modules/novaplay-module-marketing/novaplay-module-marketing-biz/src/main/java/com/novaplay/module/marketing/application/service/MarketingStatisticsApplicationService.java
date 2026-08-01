package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
public class MarketingStatisticsApplicationService {
    public CouponStatisticsDTO getCouponStatistics(GetCouponStatisticsQuery query) { return new CouponStatisticsDTO(); }
    public MembershipStatisticsDTO getMembershipStatistics(GetMembershipStatisticsQuery query) { return new MembershipStatisticsDTO(); }
    public TaskStatisticsDTO getTaskStatistics(GetTaskStatisticsQuery query) { return new TaskStatisticsDTO(); }
    public MarketingOverviewDTO getMarketingOverview(GetMarketingOverviewQuery query) { return new MarketingOverviewDTO(); }
}
