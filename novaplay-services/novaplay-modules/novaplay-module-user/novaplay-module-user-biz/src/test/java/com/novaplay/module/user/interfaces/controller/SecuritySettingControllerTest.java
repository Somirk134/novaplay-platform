package com.novaplay.module.user.interfaces.controller;

import com.novaplay.module.user.application.command.SetPayPasswordCommand;
import com.novaplay.module.user.application.dto.SecuritySettingDTO;
import com.novaplay.module.user.application.query.SecuritySettingQuery;
import com.novaplay.module.user.application.service.SecuritySettingApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Security setting endpoints: read flags and pay password setup.
 */
@ExtendWith(MockitoExtension.class)
class SecuritySettingControllerTest {

    @Mock
    private SecuritySettingApplicationService securitySettingApplicationService;
    @Mock
    private CurrentUserResolver currentUserResolver;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new SecuritySettingController(securitySettingApplicationService, currentUserResolver)).build();
    }

    @Test
    @DisplayName("GET returns security flags for the current user")
    void getSecuritySetting() throws Exception {
        when(currentUserResolver.requireUserId()).thenReturn(1L);
        when(securitySettingApplicationService.getSecuritySetting(new SecuritySettingQuery(1L)))
                .thenReturn(SecuritySettingDTO.builder()
                        .payPasswordSet(true).withdrawPasswordSet(false).build());

        mockMvc.perform(get("/api/v1/users/me/security"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.payPasswordSet").value(true))
                .andExpect(jsonPath("$.data.withdrawPasswordSet").value(false));
    }

    @Test
    @DisplayName("PUT pay-password forwards the setup command")
    void setPayPassword() throws Exception {
        when(currentUserResolver.requireUserId()).thenReturn(1L);
        when(securitySettingApplicationService.setPayPassword(eq(1L), any(SetPayPasswordCommand.class)))
                .thenReturn(SecuritySettingDTO.builder()
                        .payPasswordSet(true).withdrawPasswordSet(false).build());

        mockMvc.perform(put("/api/v1/users/me/security/pay-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.payPasswordSet").value(true));

        verify(securitySettingApplicationService).setPayPassword(eq(1L), any(SetPayPasswordCommand.class));
    }
}
