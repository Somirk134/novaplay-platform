package com.novaplay.module.social.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.social.domain.enums.OutboxStatus;
import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OutboxApplicationService {
    private final OutboxRepository outboxRepository;

    @Transactional(rollbackFor = Exception.class)
    public void enqueue(String eventType, String routingKey, Map<String, Object> payload) {
        SocialOutboxEvent event = SocialOutboxEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .routingKey(routingKey)
                .payloadJson(JSONUtil.toJsonStr(payload))
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(LocalDateTime.now())
                .build();
        outboxRepository.save(event);
    }
}
