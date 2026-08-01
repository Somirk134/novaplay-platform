package com.novaplay.module.payment.domain.gateway;

import com.novaplay.module.order.api.dto.OrderDTO;

import java.util.Optional;

public interface OrderGateway {

    Optional<OrderDTO> getOrder(Long orderId);

    void assertOrderExists(Long orderId);
}
