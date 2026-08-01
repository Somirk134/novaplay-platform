package com.novaplay.module.governance.interfaces.web;

import com.novaplay.module.governance.api.ReviewApi;
import com.novaplay.module.governance.api.ReviewQueryApi;
import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.ReviewStatisticsApi;
import com.novaplay.module.governance.api.dto.ReviewDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReviewControllerTest {

    @Mock private ReviewApi reviewApi;
    @Mock private ReviewQueryApi reviewQueryApi;
    @Mock private ReviewStatisticsApi statisticsApi;
    @Mock private ReviewReportApi reportApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new ReviewController(reviewApi, reviewQueryApi, statisticsApi, reportApi)).build();
    }

    @Test
    @DisplayName("GET /api/v1/reviews/{id} returns detail")
    void detail() throws Exception {
        ReviewDetailDTO dto = new ReviewDetailDTO();
        dto.setReviewId(1L);
        dto.setContent("好评");
        when(reviewQueryApi.getReviewById(1L, null)).thenReturn(Optional.of(dto));
        mockMvc.perform(get("/api/v1/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.content").value("好评"));
    }

    @Test
    @DisplayName("POST /api/v1/reviews creates review")
    void create() throws Exception {
        when(reviewApi.createReview(any())).thenReturn(100L);
        mockMvc.perform(post("/api/v1/reviews")
                        .contentType("application/json")
                        .content("{\"orderId\":1,\"userId\":10,\"overallScore\":5.0,\"content\":\"好\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(100));
    }
}
