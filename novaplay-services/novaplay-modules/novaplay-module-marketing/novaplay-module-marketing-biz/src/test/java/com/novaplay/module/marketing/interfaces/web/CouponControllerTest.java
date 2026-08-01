package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CouponControllerTest {

    @Mock private MarketingApi marketingApi;
    @Mock private MarketingQueryApi marketingQueryApi;
    @Mock private MarketingQueryApplicationService queryApplicationService;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new CouponController(marketingApi, marketingQueryApi, queryApplicationService)).build();
    }

    @Test void listAndClaim() throws Exception {
        when(queryApplicationService.listUserCoupons(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/coupon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        ClaimCouponResponse resp = new ClaimCouponResponse();
        resp.setUserCouponId(100L);
        resp.setCouponCode("CU001");
        when(marketingApi.claimCoupon(any())).thenReturn(resp);
        mockMvc.perform(post("/api/v1/coupon/claim")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"issueId\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userCouponId").value(100));

        UserCouponDTO dto = new UserCouponDTO();
        dto.setId(100L);
        dto.setCouponCode("CU001");
        when(queryApplicationService.getUserCoupon(100L, 1L)).thenReturn(dto);
        mockMvc.perform(get("/api/v1/coupon/100").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.couponCode").value("CU001"));

        when(marketingQueryApi.previewCouponDiscount(any())).thenReturn(new DiscountPreviewDTO());
        mockMvc.perform(post("/api/v1/coupon/preview")
                        .contentType("application/json")
                        .content("{\"userCouponId\":100,\"userId\":1,\"orderAmount\":1000}"))
                .andExpect(status().isOk());
    }
}
