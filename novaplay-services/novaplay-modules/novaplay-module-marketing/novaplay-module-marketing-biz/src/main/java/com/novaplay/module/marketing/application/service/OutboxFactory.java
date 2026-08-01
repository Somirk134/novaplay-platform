package com.novaplay.module.marketing.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.marketing.domain.enums.OutboxStatus;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public final class OutboxFactory {
    private OutboxFactory() {}

    public static MarketingOutboxEvent pending(String eventType, String routingKey,
                                               String aggregateType, String aggregateId,
                                               Map<String, Object> payload) {
        return MarketingOutboxEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .eventType(eventType)
                .routingKey(routingKey)
                .payload(JSONUtil.toJsonStr(payload))
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(LocalDateTime.now())
                .build();
    }
}
