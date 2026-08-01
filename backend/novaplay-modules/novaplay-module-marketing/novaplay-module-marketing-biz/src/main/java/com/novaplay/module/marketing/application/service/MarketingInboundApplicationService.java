package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingInboundApplicationService {
    private final MarketingCacheGateway cacheGateway;

    public void handleInbound(String eventType, String eventId, Map<String, Object> payload) {
        if (!cacheGateway.tryMarkMqProcessed(eventId)) {
            return;
        }
        // Application orchestration for order.completed, payment.success, user.registered,
        // wallet.balance.changed, operation.campaign.changed will be implemented in Phase 16.2.
    }
}
