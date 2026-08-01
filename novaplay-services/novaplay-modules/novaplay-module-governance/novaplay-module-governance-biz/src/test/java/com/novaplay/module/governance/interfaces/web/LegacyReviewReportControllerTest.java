package com.novaplay.module.governance.interfaces.web;

import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LegacyReviewReportControllerTest {
    @Mock ReviewReportApi reportApi;
    MockMvc mockMvc;

    @BeforeEach void init() {
        mockMvc = MockMvcBuilders.standaloneSetup(new LegacyReviewReportController(reportApi)).build();
    }

    @Test void report() throws Exception {
        when(reportApi.reportReview(any())).thenReturn(9L);
        mockMvc.perform(post("/api/v1/review/report")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewId\":1,\"reporterId\":2,\"reportType\":\"FRAUD\"}"))
                .andExpect(status().isOk());
    }
}
