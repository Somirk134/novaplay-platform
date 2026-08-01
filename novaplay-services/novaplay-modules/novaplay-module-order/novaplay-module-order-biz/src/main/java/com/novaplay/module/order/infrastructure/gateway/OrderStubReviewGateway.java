package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.ReviewGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderReviewGateway")
public class OrderStubReviewGateway implements ReviewGateway {

    @Override
    public boolean hasReview(Long orderId) {
        return false;
    }

    @Override
    public void notifyPendingReview(Long orderId, Long userId, Long companionId) {
        log.debug("Stub notifyPendingReview orderId={}", orderId);
    }
}
