package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.SocialQueryApi;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TopicControllerTest {

    @Mock private SocialQueryApi socialQueryApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TopicController(socialQueryApi)).build();
    }

    @Test void listHotAndTopics() throws Exception {
        when(socialQueryApi.listHotTopics(any())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/topic").param("hot", "true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        when(socialQueryApi.listTopics(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/topic"))
                .andExpect(status().isOk());
    }

    @Test void detailByIdOrCode() throws Exception {
        TopicDTO dto = new TopicDTO();
        dto.setTopicId(5L);
        dto.setTopicCode("GAME");
        when(socialQueryApi.getTopic(any())).thenReturn(dto);
        mockMvc.perform(get("/api/v1/topic/5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.topicCode").value("GAME"));
        mockMvc.perform(get("/api/v1/topic/GAME"))
                .andExpect(status().isOk());
    }
}
