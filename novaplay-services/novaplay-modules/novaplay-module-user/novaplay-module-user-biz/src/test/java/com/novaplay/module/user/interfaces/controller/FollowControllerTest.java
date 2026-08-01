package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.application.query.FollowListQuery;
import com.novaplay.module.user.application.service.FollowApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.application.vo.UserBriefVO;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Follow endpoints: current-user resolution, delegation to the
 * application service and the unified Result envelope.
 */
@ExtendWith(MockitoExtension.class)
class FollowControllerTest {

    @Mock
    private FollowApplicationService followApplicationService;
    @Mock
    private CurrentUserResolver currentUserResolver;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new FollowController(followApplicationService, currentUserResolver)).build();
        when(currentUserResolver.requireUserId()).thenReturn(1L);
    }

    @Test
    @DisplayName("POST /{id}/follow follows on behalf of the current user")
    void follow() throws Exception {
        mockMvc.perform(post("/api/v1/users/2/follow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(followApplicationService).follow(1L, 2L);
    }

    @Test
    @DisplayName("DELETE /{id}/follow unfollows on behalf of the current user")
    void unfollow() throws Exception {
        mockMvc.perform(delete("/api/v1/users/2/follow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(followApplicationService).unfollow(1L, 2L);
    }

    @Test
    @DisplayName("GET /me/following returns the paged brief cards")
    void followingList() throws Exception {
        PageResult<UserBriefVO> page = PageResult.of(List.of(
                UserBriefVO.builder().userId(2L).nickname("星河").mutual(true).build()), 1, 1, 10);
        when(followApplicationService.followingList(eq(1L), any(FollowListQuery.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/users/me/following"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].userId").value(2))
                .andExpect(jsonPath("$.data.list[0].mutual").value(true));
    }

    @Test
    @DisplayName("GET /{id}/follow/mutual returns the mutual flag")
    void isMutual() throws Exception {
        when(followApplicationService.isMutual(1L, 2L)).thenReturn(true);
        mockMvc.perform(get("/api/v1/users/2/follow/mutual"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }
}
