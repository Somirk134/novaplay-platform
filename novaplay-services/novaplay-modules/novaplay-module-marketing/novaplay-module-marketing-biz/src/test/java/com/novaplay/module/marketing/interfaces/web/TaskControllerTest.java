package com.novaplay.module.marketing.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import org.junit.jupiter.api.BeforeEach;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock private MarketingQueryApplicationService queryApplicationService;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TaskController(queryApplicationService)).build();
    }

    @Test void listAndRecords() throws Exception {
        when(queryApplicationService.listTasks(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/task"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        when(queryApplicationService.listUserTaskRecords(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/task/record").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
