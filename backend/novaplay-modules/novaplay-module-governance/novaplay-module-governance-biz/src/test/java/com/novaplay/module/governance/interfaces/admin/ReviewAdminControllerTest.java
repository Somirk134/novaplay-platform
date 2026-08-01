package com.novaplay.module.governance.interfaces.admin;

import com.novaplay.module.governance.api.ReviewApi;
import com.novaplay.module.governance.api.ReviewQueryApi;
import com.novaplay.module.governance.api.ReviewReportApi;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReviewAdminControllerTest {

    @Mock private ReviewApi reviewApi;
    @Mock private ReviewQueryApi reviewQueryApi;
    @Mock private ReviewReportApi reportApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new ReviewAdminController(reviewApi, reviewQueryApi, reportApi)).build();
    }

    @Test
    @DisplayName("GET /api/v1/admin/reviews/{id} returns detail")
    void detail() throws Exception {
        ReviewDetailDTO dto = new ReviewDetailDTO();
        dto.setReviewId(1L);
        when(reviewQueryApi.getReviewById(1L, null)).thenReturn(Optional.of(dto));
        mockMvc.perform(get("/api/v1/admin/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    @DisplayName("POST /api/v1/admin/reviews/{id}/approve approves review")
    void approve() throws Exception {
        mockMvc.perform(post("/api/v1/admin/reviews/1/approve").param("auditorId", "99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(reviewApi).approveReview(1L, 99L);
    }
}
