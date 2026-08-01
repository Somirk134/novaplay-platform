package com.novaplay.module.search.interfaces.admin;

import com.novaplay.module.search.application.query.HotKeywordQuery;
import com.novaplay.module.search.application.service.SearchAdminApplicationService;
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
class SearchAdminControllerTest {
    @Mock private SearchAdminApplicationService adminService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SearchAdminController(adminService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/admin/search/hot returns list")
    void hot() throws Exception {
        when(adminService.listHotKeywords(any(HotKeywordQuery.class))).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/admin/search/hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
