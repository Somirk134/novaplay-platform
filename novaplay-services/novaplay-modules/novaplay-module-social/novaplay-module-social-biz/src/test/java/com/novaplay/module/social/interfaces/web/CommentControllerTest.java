package com.novaplay.module.social.interfaces.web;

import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {

    @Mock private SocialApi socialApi;
    @Mock private SocialQueryApi socialQueryApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CommentController(socialApi, socialQueryApi)).build();
    }

    @Test void commentEndpoints() throws Exception {
        when(socialApi.createComment(any())).thenReturn(20L);
        mockMvc.perform(post("/api/v1/comment")
                        .contentType("application/json")
                        .content("{\"postId\":1,\"userId\":2,\"content\":\"nice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(20));
        mockMvc.perform(delete("/api/v1/comment/20").param("operatorId", "2")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/comment/20/like").param("userId", "2")).andExpect(status().isOk());
    }
}
