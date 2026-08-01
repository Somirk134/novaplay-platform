package com.novaplay.module.operation.interfaces.admin;

import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OperationAdminControllerTest {
    @Mock private OperationApi operationApi;
    @Mock private OperationQueryApi operationQueryApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OperationAdminController(operationApi, operationQueryApi)).build();
    }

    @Test
    @DisplayName("POST /api/v1/admin/banner creates banner")
    void createBanner() throws Exception {
        when(operationApi.createBanner(any())).thenReturn(1L);
        mockMvc.perform(post("/api/v1/admin/banner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slotCode\":\"HOME\",\"title\":\"t\",\"imageUrl\":\"img\",\"timeWindow\":{\"startAt\":\"2026-01-01T00:00:00\",\"endAt\":\"2026-12-31T23:59:59\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(1));
    }
}
