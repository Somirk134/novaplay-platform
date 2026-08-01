package com.novaplay.module.wallet.infrastructure.gateway;

import com.novaplay.module.order.api.OrderApi;
import com.novaplay.module.order.api.dto.OrderDTO;
import com.novaplay.module.wallet.domain.gateway.OrderGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class OrderGatewayImpl implements OrderGateway {
    private final OrderApi orderApi;

    @Override
    public Optional<OrderDTO> getOrder(Long orderId) {
        return orderApi.getOrder(orderId);
    }
}
