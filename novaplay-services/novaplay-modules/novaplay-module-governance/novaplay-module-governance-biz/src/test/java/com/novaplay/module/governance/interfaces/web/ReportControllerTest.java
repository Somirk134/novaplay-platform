package com.novaplay.module.governance.interfaces.web;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock private ReportApi reportApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ReportController(reportApi)).build();
    }

    @Test
    @DisplayName("POST /api/v1/report creates report")
    void create() throws Exception {
        CreateReportResponse resp = new CreateReportResponse();
        resp.setReportId(1L);
        resp.setStatus("PENDING");
        when(reportApi.createReport(any())).thenReturn(resp);
        mockMvc.perform(post("/api/v1/report")
                        .contentType("application/json")
                        .content("{\"targetType\":\"POST\",\"targetId\":1,\"reportType\":\"FRAUD\",\"reporterId\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.reportId").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/report/{id} returns detail")
    void detail() throws Exception {
        ReportDetailDTO dto = new ReportDetailDTO();
        dto.setReportId(1L);
        dto.setStatus("PENDING");
        when(reportApi.queryReport(1L)).thenReturn(Optional.of(dto));
        mockMvc.perform(get("/api/v1/report/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    @DisplayName("DELETE /api/v1/report/{id} cancels report")
    void cancel() throws Exception {
        mockMvc.perform(delete("/api/v1/report/1").param("reporterId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
