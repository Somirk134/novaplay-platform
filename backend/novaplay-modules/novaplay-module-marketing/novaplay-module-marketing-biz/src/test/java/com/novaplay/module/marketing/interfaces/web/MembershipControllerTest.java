package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.module.marketing.api.MarketingApi;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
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
class MembershipControllerTest {

    @Mock private MarketingApi marketingApi;
    @Mock private MarketingQueryApi marketingQueryApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MembershipController(marketingApi, marketingQueryApi)).build();
    }

    @Test void currentLevelsAndSubscribe() throws Exception {
        MembershipDTO dto = new MembershipDTO();
        dto.setLevelCode("GOLD");
        when(marketingQueryApi.getUserMembership(any())).thenReturn(dto);
        mockMvc.perform(get("/api/v1/membership").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.levelCode").value("GOLD"));

        MembershipLevelDTO level = new MembershipLevelDTO();
        level.setLevelCode("GOLD");
        when(marketingQueryApi.listMembershipLevels()).thenReturn(List.of(level));
        mockMvc.perform(get("/api/v1/membership/levels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        when(marketingApi.grantMembership(any())).thenReturn(10L);
        mockMvc.perform(post("/api/v1/membership/subscribe")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"levelCode\":\"GOLD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(10));
    }
}
