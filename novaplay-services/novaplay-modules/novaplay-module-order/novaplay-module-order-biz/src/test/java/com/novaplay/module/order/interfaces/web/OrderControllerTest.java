package com.novaplay.module.order.interfaces.web;

import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.service.OrderApplicationService;
import com.novaplay.module.order.application.service.OrderQueryApplicationService;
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
class OrderControllerTest {

    @Mock private OrderApplicationService applicationService;
    @Mock private OrderQueryApplicationService queryApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new OrderController(applicationService, queryApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/orders/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any()))
                .thenReturn(OrderDetailDTO.builder().orderId(1L).orderNo("O001").build());
        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.orderNo").value("O001"));
    }

    @Test
    @DisplayName("POST /api/v1/orders creates order")
    void create() throws Exception {
        when(applicationService.create(any())).thenReturn(100L);
        mockMvc.perform(post("/api/v1/orders")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"companionId\":2,\"gameId\":1,\"serviceId\":10,\"pricingType\":\"PER_GAME\",\"quantity\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(100));
    }
}
