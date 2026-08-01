package com.novaplay.module.payment.interfaces.web;

import com.novaplay.module.payment.application.dto.PaymentDetailDTO;
import com.novaplay.module.payment.application.service.PaymentApplicationService;
import com.novaplay.module.payment.application.service.PaymentQueryApplicationService;
import com.novaplay.module.payment.application.service.RefundApplicationService;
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
class PaymentControllerTest {

    @Mock private PaymentApplicationService applicationService;
    @Mock private PaymentQueryApplicationService queryApplicationService;
    @Mock private RefundApplicationService refundApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new PaymentController(applicationService, queryApplicationService, refundApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/payments/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any()))
                .thenReturn(PaymentDetailDTO.builder().paymentId(1L).paymentNo("P001").build());
        mockMvc.perform(get("/api/v1/payments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.paymentNo").value("P001"));
    }

    @Test
    @DisplayName("POST /api/v1/payments creates payment")
    void create() throws Exception {
        when(applicationService.createPayment(any())).thenReturn("P12345");
        mockMvc.perform(post("/api/v1/payments")
                        .contentType("application/json")
                        .content("{\"orderId\":1,\"userId\":100,\"payAmount\":1000,\"payChannel\":\"WECHAT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value("P12345"));
    }
}
