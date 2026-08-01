package com.novaplay.module.auth.interfaces.controller;

import com.novaplay.module.auth.application.command.SendVerifyCodeCommand;
import com.novaplay.module.auth.application.dto.CaptchaDTO;
import com.novaplay.module.auth.application.service.CaptchaApplicationService;
import com.novaplay.module.auth.application.service.VerifyCodeApplicationService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web layer contract for the anonymous captcha / verify-code endpoints,
 * exercised through a standalone MockMvc so the wrapping Result envelope
 * and request binding are validated without a full Spring context.
 */
@ExtendWith(MockitoExtension.class)
class CaptchaControllerTest {

    @Mock
    private CaptchaApplicationService captchaApplicationService;
    @Mock
    private VerifyCodeApplicationService verifyCodeApplicationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CaptchaController(captchaApplicationService, verifyCodeApplicationService))
                .build();
    }

    @Test
    @DisplayName("GET /captcha returns the generated captcha wrapped in a success Result")
    void captcha_returnsDto() throws Exception {
        when(captchaApplicationService.generate()).thenReturn(CaptchaDTO.builder()
                .captchaId("cid-1").imageBase64("data:image/png;base64,AAAA").expireSeconds(300).build());

        mockMvc.perform(get("/api/v1/auth/captcha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.captchaId").value("cid-1"))
                .andExpect(jsonPath("$.data.expireSeconds").value(300));
    }

    @Test
    @DisplayName("POST /verify-code binds the request and dispatches a send command")
    void sendVerifyCode_dispatches() throws Exception {
        String body = "{"
                + "\"receiver\":\"13800138000\","
                + "\"receiverType\":\"PHONE\","
                + "\"bizType\":\"LOGIN\","
                + "\"captchaId\":\"cid-1\","
                + "\"captchaCode\":\"aB3d\"}";

        mockMvc.perform(post("/api/v1/auth/verify-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(verifyCodeApplicationService).send(any(SendVerifyCodeCommand.class));
    }
}
