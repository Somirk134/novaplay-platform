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
class FollowControllerTest {

    @Mock private SocialApi socialApi;
    @Mock private SocialQueryApi socialQueryApi;
    private MockMvc mockMvc;

    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FollowController(socialApi, socialQueryApi)).build();
    }

    @Test void listFollowersAndFollowing() throws Exception {
        when(socialQueryApi.listFollowers(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/follow").param("mode", "followers"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        when(socialQueryApi.listFollowing(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        mockMvc.perform(get("/api/v1/follow").param("mode", "following"))
                .andExpect(status().isOk());
    }

    @Test void followAndUnfollow() throws Exception {
        mockMvc.perform(post("/api/v1/follow")
                        .contentType("application/json")
                        .content("{\"followerId\":1,\"followType\":\"USER\",\"followTargetId\":2}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/follow")
                        .contentType("application/json")
                        .content("{\"followerId\":1,\"followType\":\"USER\",\"followTargetId\":2}"))
                .andExpect(status().isOk());
    }
}
