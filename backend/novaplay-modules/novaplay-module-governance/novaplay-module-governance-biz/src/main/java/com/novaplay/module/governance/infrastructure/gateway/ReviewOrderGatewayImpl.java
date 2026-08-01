package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.order.api.OrderApi;
import com.novaplay.module.order.api.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component("governanceOrderGateway")
@Profile("!standalone")
@RequiredArgsConstructor
public class ReviewOrderGatewayImpl implements OrderGateway {

    private final OrderApi orderApi;

    @Override
    public Optional<OrderSnapshot> getOrder(Long orderId) {
        return orderApi.getOrder(orderId).map(this::toSnapshot);
    }

    @Override
    public boolean isReviewable(Long orderId, Long userId) {
        return orderApi.getOrder(orderId)
                .map(o -> "PENDING_REVIEW".equals(o.getStatus()) && o.getUserId().equals(userId))
                .orElse(false);
    }

    @Override
    public LocalDateTime getCompletedAt(Long orderId) {
        return orderApi.getOrder(orderId).map(OrderDTO::getCompletedAt).orElse(null);
    }

    private OrderSnapshot toSnapshot(OrderDTO o) {
        return new OrderSnapshot(o.getOrderId(), o.getUserId(), o.getCompanionId(),
                o.getStudioId(), o.getStatus());
    }
}
