package com.novaplay.module.order.interfaces.admin;

import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.dto.OrderSearchResultDTO;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OrderAdminControllerTest {

    @Mock private OrderApplicationService applicationService;
    @Mock private OrderQueryApplicationService queryApplicationService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new OrderAdminController(applicationService, queryApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/admin/orders/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any()))
                .thenReturn(OrderDetailDTO.builder().orderId(1L).orderNo("O001").build());
        mockMvc.perform(get("/api/v1/admin/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.orderNo").value("O001"));
    }

    @Test
    @DisplayName("GET /api/v1/admin/orders/search returns page")
    void search() throws Exception {
        when(queryApplicationService.search(any()))
                .thenReturn(OrderSearchResultDTO.builder().total(0L).items(List.of()).build());
        mockMvc.perform(get("/api/v1/admin/orders/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    @DisplayName("POST /api/v1/admin/orders/{id}/close closes order")
    void close() throws Exception {
        mockMvc.perform(post("/api/v1/admin/orders/1/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
