package com.novaplay.module.studio.interfaces.web;

import com.novaplay.module.studio.application.dto.StudioDetailDTO;
import com.novaplay.module.studio.application.service.StudioApplicationService;
import com.novaplay.module.studio.application.service.StudioMemberApplicationService;
import com.novaplay.module.studio.application.service.StudioQueryApplicationService;
import com.novaplay.module.studio.application.service.StudioStatisticsApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StudioControllerTest {

    @Mock private StudioApplicationService applicationService;
    @Mock private StudioQueryApplicationService queryApplicationService;
    @Mock private StudioMemberApplicationService memberApplicationService;
    @Mock private StudioStatisticsApplicationService statisticsApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new StudioController(applicationService, queryApplicationService,
                        memberApplicationService, statisticsApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/studios/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any()))
                .thenReturn(StudioDetailDTO.builder().studioId(1L).studioNo("S001").build());
        mockMvc.perform(get("/api/v1/studios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.studioNo").value("S001"));
    }

    @Test
    @DisplayName("PUT /api/v1/studios/{id}/profile updates profile")
    void updateProfile() throws Exception {
        mockMvc.perform(put("/api/v1/studios/1/profile")
                        .contentType("application/json")
                        .content("{\"studioName\":\"新名称\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
