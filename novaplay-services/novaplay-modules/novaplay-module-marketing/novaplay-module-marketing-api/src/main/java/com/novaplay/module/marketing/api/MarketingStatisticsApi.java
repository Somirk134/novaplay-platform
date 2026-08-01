package com.novaplay.module.marketing.api;

import com.novaplay.module.marketing.api.dto.*;

public interface MarketingStatisticsApi {
    CouponStatisticsDTO getCouponStatistics(GetCouponStatisticsQuery query);
    MembershipStatisticsDTO getMembershipStatistics(GetMembershipStatisticsQuery query);
    TaskStatisticsDTO getTaskStatistics(GetTaskStatisticsQuery query);
    MarketingOverviewDTO getMarketingOverview(GetMarketingOverviewQuery query);
}
