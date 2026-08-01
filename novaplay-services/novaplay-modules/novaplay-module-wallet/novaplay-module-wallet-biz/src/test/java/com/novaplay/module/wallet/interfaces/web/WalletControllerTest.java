package com.novaplay.module.wallet.interfaces.web;

import com.novaplay.module.wallet.application.dto.WalletDetailDTO;
import com.novaplay.module.wallet.application.service.WalletApplicationService;
import com.novaplay.module.wallet.application.service.WalletQueryApplicationService;
import com.novaplay.module.wallet.application.service.WithdrawApplicationService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class WalletControllerTest {
    @Mock private WalletApplicationService applicationService;
    @Mock private WalletQueryApplicationService queryApplicationService;
    @Mock private WithdrawApplicationService withdrawApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new WalletController(applicationService, queryApplicationService, withdrawApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/wallets/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any())).thenReturn(WalletDetailDTO.builder().accountId(1L).ownerId(100L).build());
        mockMvc.perform(get("/api/v1/wallets/1")).andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0)).andExpect(jsonPath("$.data.accountId").value(1));
    }

    @Test
    @DisplayName("POST /api/v1/wallets creates wallet")
    void create() throws Exception {
        when(applicationService.createWallet(any())).thenReturn(1L);
        mockMvc.perform(post("/api/v1/wallets").contentType("application/json").content("{\"ownerId\":100,\"ownerType\":\"USER\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0)).andExpect(jsonPath("$.data").value(1));
    }
}
