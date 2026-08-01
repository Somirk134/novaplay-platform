package com.novaplay.module.social.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.SocialStatisticsApi;
import com.novaplay.module.social.api.dto.*;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class SocialAdminControllerTest {

    @Mock private SocialApi socialApi;
    @Mock private SocialQueryApi socialQueryApi;
    @Mock private SocialStatisticsApi socialStatisticsApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new SocialAdminController(socialApi, socialQueryApi, socialStatisticsApi)).build();
    }

    @Test void adminEndpoints() throws Exception {
        when(socialQueryApi.listPosts(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/admin/post")).andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));

        when(socialApi.createTopic(any())).thenReturn(5L);
        mockMvc.perform(post("/api/v1/admin/topic")
                        .contentType("application/json")
                        .content("{\"topicCode\":\"T1\",\"name\":\"topic\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(5));

        SocialAdminStatisticsDTO stats = new SocialAdminStatisticsDTO();
        stats.setPublishedPostCount(10L);
        when(socialStatisticsApi.getAdminStatistics()).thenReturn(stats);
        mockMvc.perform(get("/api/v1/admin/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publishedPostCount").value(10));

        mockMvc.perform(post("/api/v1/admin/post/1/publish")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/post/1/hide")).andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/admin/post/1")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/topic/1/online")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/topic/1/offline")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/topic/1/hot")
                        .contentType("application/json")
                        .content("{\"hotFlag\":true,\"sortOrder\":1}"))
                .andExpect(status().isOk());
    }
}
