package com.novaplay.module.marketing.domain.model;

import com.novaplay.module.marketing.domain.enums.OutboxStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MarketingOutboxEvent {
    private Long id;
    private String eventId;
    private String aggregateType;
    private String aggregateId;
    private String eventType;
    private String routingKey;
    private String payload;
    private OutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String lastError;

    public void markSent(LocalDateTime now) {
        status = OutboxStatus.SENT;
        sentAt = now;
        lastError = null;
    }

    public void markFailed(String message, LocalDateTime nextRetry) {
        status = OutboxStatus.PENDING;
        retryCount++;
        lastError = message;
        nextRetryAt = nextRetry;
    }

    public void markDead(String message) {
        status = OutboxStatus.DEAD;
        lastError = message;
    }

    public void resetPending(LocalDateTime nextRetry) {
        status = OutboxStatus.PENDING;
        nextRetryAt = nextRetry;
    }
}
