package com.novaplay.module.companion.interfaces.admin;

import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.application.service.CompanionServiceApplicationService;
import com.novaplay.module.companion.application.service.CompanionAdminQueryApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CompanionAdminControllerTest {

    @Mock private CompanionApplicationService applicationService;
    @Mock private CompanionServiceApplicationService serviceApplicationService;
    @Mock private CompanionAdminQueryApplicationService adminQueryApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new CompanionAdminController(applicationService, serviceApplicationService, adminQueryApplicationService)).build();
    }

    @Test
    @DisplayName("POST /api/v1/admin/companions/audit")
    void audit() throws Exception {
        mockMvc.perform(post("/api/v1/admin/companions/audit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"applyId\":1,\"approved\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
