package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.OrderGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component("governanceOrderGateway")
@Profile("standalone")
public class ReviewStubOrderGateway implements OrderGateway {

    @Override
    public Optional<OrderSnapshot> getOrder(Long orderId) {
        return Optional.empty();
    }

    @Override
    public boolean isReviewable(Long orderId, Long userId) {
        return false;
    }

    @Override
    public LocalDateTime getCompletedAt(Long orderId) {
        return null;
    }
}
