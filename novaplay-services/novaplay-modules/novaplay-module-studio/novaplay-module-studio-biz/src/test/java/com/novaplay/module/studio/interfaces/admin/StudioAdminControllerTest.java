package com.novaplay.module.studio.interfaces.admin;

import com.novaplay.module.studio.application.service.StudioApplicationService;
import com.novaplay.module.studio.application.service.StudioMemberApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StudioAdminControllerTest {

    @Mock private StudioApplicationService applicationService;
    @Mock private StudioMemberApplicationService memberApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new StudioAdminController(applicationService, memberApplicationService)).build();
    }

    @Test
    @DisplayName("POST /api/v1/admin/studios/{id}/enable enables studio")
    void enable() throws Exception {
        mockMvc.perform(post("/api/v1/admin/studios/1/enable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    @DisplayName("POST /api/v1/admin/studios/audit audits apply")
    void audit() throws Exception {
        mockMvc.perform(post("/api/v1/admin/studios/audit")
                        .contentType("application/json")
                        .content("{\"applyId\":1,\"approved\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
