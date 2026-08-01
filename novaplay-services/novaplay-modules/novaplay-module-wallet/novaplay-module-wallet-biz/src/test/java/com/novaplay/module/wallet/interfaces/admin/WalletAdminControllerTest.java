package com.novaplay.module.wallet.interfaces.admin;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class WalletAdminControllerTest {
    @Mock private WalletApplicationService applicationService;
    @Mock private WalletQueryApplicationService queryApplicationService;
    @Mock private WithdrawApplicationService withdrawApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new WalletAdminController(applicationService, queryApplicationService, withdrawApplicationService)).build();
    }

    @Test
    @DisplayName("GET admin wallet detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any())).thenReturn(WalletDetailDTO.builder().accountId(1L).build());
        mockMvc.perform(get("/api/v1/admin/wallets/1")).andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
    }
}
