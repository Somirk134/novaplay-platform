package com.novaplay.module.operation.interfaces.web;

import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.BannerDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OperationControllerTest {
    @Mock private OperationApi operationApi;
    @Mock private OperationQueryApi operationQueryApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OperationController(operationApi, operationQueryApi)).build();
    }

    @Test
    @DisplayName("GET /api/v1/banner returns list")
    void banners() throws Exception {
        when(operationQueryApi.listActiveBanners(any())).thenReturn(List.of(new BannerDTO()));
        mockMvc.perform(get("/api/v1/banner").param("slot", "HOME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
