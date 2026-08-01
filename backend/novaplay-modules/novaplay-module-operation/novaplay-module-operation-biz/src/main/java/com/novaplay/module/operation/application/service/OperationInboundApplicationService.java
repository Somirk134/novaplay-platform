package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.repository.CampaignRepository;
import com.novaplay.module.operation.infrastructure.mq.OperationInboundConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Slf4j
@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationInboundApplicationService {
    private final OperationCacheGateway cacheGateway;
    private final CampaignRepository campaignRepository;
    private final CampaignApplicationService campaignApplicationService;

    @Transactional(rollbackFor = Exception.class)
    public void handleInbound(String eventType, String eventId, OperationInboundConsumer.Payload payload) {
        if (!cacheGateway.tryMarkMqProcessed(eventId)) {
            log.debug("Skip duplicate inbound event {}", eventId);
            return;
        }
        if (eventType == null) return;
        switch (eventType) {
            case "order.completed" -> handleOrderCompleted(payload);
            case "payment.success" -> handlePaymentSuccess(payload);
            case "governance.review.approved" -> log.info("Review approved projection, reviewId={}", payload.getReviewId());
            case "search.hot.updated" -> log.info("Hot keyword projection, keyword={}", payload.getKeyword());
            default -> log.debug("Unhandled inbound event type: {}", eventType);
        }
    }

    private void handleOrderCompleted(OperationInboundConsumer.Payload payload) {
        if (payload.getCampaignId() != null && payload.getUserId() != null) {
            campaignApplicationService.recordParticipation(payload.getCampaignId(), payload.getUserId(), "ORDER", LocalDateTime.now());
        }
    }

    private void handlePaymentSuccess(OperationInboundConsumer.Payload payload) {
        if (payload.getCampaignId() != null && payload.getUserId() != null) {
            campaignApplicationService.recordParticipation(payload.getCampaignId(), payload.getUserId(), "PAYMENT", LocalDateTime.now());
        }
    }
}
