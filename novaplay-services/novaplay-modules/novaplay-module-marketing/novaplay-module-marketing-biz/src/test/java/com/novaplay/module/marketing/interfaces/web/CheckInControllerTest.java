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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CheckInControllerTest {

    @Mock private MarketingApi marketingApi;
    @Mock private MarketingQueryApi marketingQueryApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CheckInController(marketingApi, marketingQueryApi)).build();
    }

    @Test void checkInAndStatus() throws Exception {
        CheckInResponse resp = new CheckInResponse();
        resp.setContinuousDays(5);
        resp.setRewarded(false);
        when(marketingApi.recordCheckIn(any())).thenReturn(resp);
        mockMvc.perform(post("/api/v1/checkin")
                        .contentType("application/json")
                        .content("{\"userId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.continuousDays").value(5));

        CheckInStatusDTO status = new CheckInStatusDTO();
        status.setCheckedInToday(true);
        status.setContinuousDays(5);
        when(marketingQueryApi.getCheckInStatus(any())).thenReturn(status);
        mockMvc.perform(get("/api/v1/checkin/status").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.checkedInToday").value(true));
    }
}
