package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PostControllerTest {

    @Mock private SocialApi socialApi;
    @Mock private SocialQueryApi socialQueryApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PostController(socialApi, socialQueryApi)).build();
    }

    @Test void createAndDetail() throws Exception {
        when(socialApi.createPost(any())).thenReturn(100L);
        mockMvc.perform(post("/api/v1/post")
                        .contentType("application/json")
                        .content("{\"authorId\":1,\"content\":\"hello\",\"visibility\":\"PUBLIC\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(100));

        PostDTO dto = new PostDTO();
        dto.setPostId(100L);
        dto.setContent("hello");
        when(socialQueryApi.getPost(any())).thenReturn(dto);
        mockMvc.perform(get("/api/v1/post/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").value("hello"));
    }

    @Test void listAndLike() throws Exception {
        when(socialQueryApi.listPosts(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/post"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        mockMvc.perform(post("/api/v1/post/1/like").param("userId", "2"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/post/1/like").param("userId", "2"))
                .andExpect(status().isOk());
    }
}
