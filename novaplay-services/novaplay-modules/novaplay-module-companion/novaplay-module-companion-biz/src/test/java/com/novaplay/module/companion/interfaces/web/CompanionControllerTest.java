package com.novaplay.module.companion.interfaces.web;

import com.novaplay.module.companion.application.dto.CompanionDetailDTO;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.application.service.CompanionGameApplicationService;
import com.novaplay.module.companion.application.service.CompanionQueryApplicationService;
import com.novaplay.module.companion.application.service.CompanionScheduleApplicationService;
import com.novaplay.module.companion.application.service.CompanionServiceApplicationService;
import com.novaplay.module.companion.application.service.CompanionStatusApplicationService;
import com.novaplay.module.companion.application.service.CompanionTagApplicationService;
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
class CompanionControllerTest {

    @Mock private CompanionApplicationService applicationService;
    @Mock private CompanionQueryApplicationService queryApplicationService;
    @Mock private CompanionGameApplicationService gameApplicationService;
    @Mock private CompanionServiceApplicationService serviceApplicationService;
    @Mock private CompanionScheduleApplicationService scheduleApplicationService;
    @Mock private CompanionStatusApplicationService statusApplicationService;
    @Mock private CompanionTagApplicationService tagApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new CompanionController(applicationService, queryApplicationService,
                        gameApplicationService, serviceApplicationService,
                        scheduleApplicationService, statusApplicationService,
                        tagApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/companions/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any()))
                .thenReturn(CompanionDetailDTO.builder().companionId(1L).companionNo("C001").build());
        mockMvc.perform(get("/api/v1/companions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.companionNo").value("C001"));
    }

    @Test
    @DisplayName("PUT /api/v1/companions/{id}/games binds game")
    void bindGame() throws Exception {
        when(gameApplicationService.bindGame(any())).thenReturn(100L);
        mockMvc.perform(put("/api/v1/companions/1/games")
                        .contentType("application/json")
                        .content("{\"gameId\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(100));
    }
}
