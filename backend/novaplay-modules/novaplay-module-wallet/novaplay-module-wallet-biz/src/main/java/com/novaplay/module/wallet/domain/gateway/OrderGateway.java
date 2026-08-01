package com.novaplay.module.wallet.domain.gateway;

import com.novaplay.module.order.api.dto.OrderDTO;
import java.util.Optional;

public interface OrderGateway {
    Optional<OrderDTO> getOrder(Long orderId);
}
