package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.OutboxStatus;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class OperationOutboxEvent {
    private Long id;
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private OutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String errorMessage;

    public void markSent(LocalDateTime now) {
        status = OutboxStatus.SENT;
        sentAt = now;
        errorMessage = null;
    }

    public void markFailed(String message, LocalDateTime nextRetry) {
        status = OutboxStatus.FAILED;
        retryCount++;
        errorMessage = message;
        nextRetryAt = nextRetry;
    }

    public void resetPending(LocalDateTime nextRetry) {
        status = OutboxStatus.PENDING;
        nextRetryAt = nextRetry;
    }
}
