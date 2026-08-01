package com.novaplay.module.order.api;

import com.novaplay.module.order.api.dto.OrderDTO;

import java.util.Optional;

/**
 * Published command API of the order domain.
 */
public interface OrderApi {

    Optional<OrderDTO> getOrder(Long orderId);

    Optional<OrderDTO> getOrderByNo(String orderNo);

    boolean existsActiveOrder(Long userId, Long companionId);
}
