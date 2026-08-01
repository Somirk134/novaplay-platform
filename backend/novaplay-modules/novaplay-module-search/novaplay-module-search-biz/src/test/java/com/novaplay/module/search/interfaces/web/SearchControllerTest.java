package com.novaplay.module.search.interfaces.web;

import com.novaplay.module.search.api.SearchApi;
import com.novaplay.module.search.api.SearchQueryApi;
import com.novaplay.module.search.api.dto.SearchResultDTO;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SearchControllerTest {
    @Mock private SearchApi searchApi;
    @Mock private SearchQueryApi searchQueryApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SearchController(searchApi, searchQueryApi)).build();
    }

    @Test
    @DisplayName("GET /api/v1/search/global returns result")
    void global() throws Exception {
        SearchResultDTO dto = new SearchResultDTO();
        dto.setTotal(5L);
        when(searchQueryApi.globalSearch(any())).thenReturn(dto);
        mockMvc.perform(get("/api/v1/search/global").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(5));
    }
}
