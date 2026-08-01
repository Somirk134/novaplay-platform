package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.module.marketing.api.MarketingStatisticsApi;
import com.novaplay.module.marketing.api.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminStatisticsControllerTest {

    @Mock private MarketingStatisticsApi marketingStatisticsApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AdminStatisticsController(marketingStatisticsApi)).build();
    }

    @Test void overviewAndCoupon() throws Exception {
        MarketingOverviewDTO overview = new MarketingOverviewDTO();
        when(marketingStatisticsApi.getMarketingOverview(any())).thenReturn(overview);
        mockMvc.perform(get("/api/v1/admin/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        CouponStatisticsDTO stats = new CouponStatisticsDTO();
        when(marketingStatisticsApi.getCouponStatistics(any())).thenReturn(stats);
        mockMvc.perform(get("/api/v1/admin/statistics/coupon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
