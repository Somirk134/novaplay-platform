package com.novaplay.module.marketing.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.CouponApplicationService;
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
class AdminCouponControllerTest {

    @Mock private MarketingApi marketingApi;
    @Mock private CouponApplicationService couponApplicationService;
    @Mock private MarketingQueryApplicationService queryApplicationService;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new AdminCouponController(marketingApi, couponApplicationService, queryApplicationService)).build();
    }

    @Test void templateAndIssue() throws Exception {
        when(queryApplicationService.listCouponTemplates(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/admin/coupon/template"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        when(marketingApi.createCouponTemplate(any())).thenReturn(1L);
        mockMvc.perform(post("/api/v1/admin/coupon/template")
                        .contentType("application/json")
                        .content("{\"templateCode\":\"T1\",\"templateName\":\"name\",\"couponType\":\"FULL_REDUCTION\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(1));

        mockMvc.perform(put("/api/v1/admin/coupon/template")
                        .contentType("application/json")
                        .content("{\"id\":1,\"templateName\":\"updated\"}"))
                .andExpect(status().isOk());

        when(queryApplicationService.listCouponIssues(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/admin/coupon/issue"))
                .andExpect(status().isOk());

        when(marketingApi.createCouponIssue(any())).thenReturn(10L);
        mockMvc.perform(post("/api/v1/admin/coupon/issue")
                        .contentType("application/json")
                        .content("{\"issueCode\":\"I1\",\"templateId\":1,\"totalCount\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(10));
    }
}
