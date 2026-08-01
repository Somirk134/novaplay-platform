package com.novaplay.module.governance.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OutboxApplicationService {

    private final OutboxRepository outboxRepository;

    public GovOutboxEvent enqueue(String eventType, String routingKey, String aggregateType,
                                  Long aggregateId, Map<String, Object> payload) {
        GovOutboxEvent event = GovOutboxEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .routingKey(routingKey)
                .payloadJson(JSONUtil.toJsonStr(payload))
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .status(GovOutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(LocalDateTime.now())
                .build();
        return outboxRepository.save(event);
    }
}
