package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class GovOutboxEvent {
    private Long id;
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private String aggregateType;
    private Long aggregateId;
    private GovOutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String lastError;

    public void markSent(LocalDateTime now) {
        status = GovOutboxStatus.SENT;
        sentAt = now;
        lastError = null;
    }

    public void markRetry(String message, LocalDateTime nextRetry) {
        retryCount++;
        lastError = message;
        nextRetryAt = nextRetry;
        if (retryCount >= 3) {
            status = GovOutboxStatus.DEAD;
        } else {
            status = GovOutboxStatus.PENDING;
        }
    }
}
