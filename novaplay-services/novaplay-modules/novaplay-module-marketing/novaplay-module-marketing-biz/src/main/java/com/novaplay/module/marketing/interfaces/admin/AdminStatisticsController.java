package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.marketing.api.MarketingStatisticsApi;
import com.novaplay.module.marketing.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/statistics")
public class AdminStatisticsController {
    private final MarketingStatisticsApi marketingStatisticsApi;

    @GetMapping("/overview")
    public Result<MarketingOverviewDTO> overview(GetMarketingOverviewQuery query) {
        return Result.success(marketingStatisticsApi.getMarketingOverview(query));
    }

    @GetMapping("/coupon")
    public Result<CouponStatisticsDTO> coupon(GetCouponStatisticsQuery query) {
        return Result.success(marketingStatisticsApi.getCouponStatistics(query));
    }
}
