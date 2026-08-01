package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OutboxApplicationService {
    private final OutboxRepository outboxRepository;

    @Transactional(rollbackFor = Exception.class)
    public void enqueue(String eventType, String routingKey, String aggregateType,
                        String aggregateId, Map<String, Object> payload) {
        MarketingOutboxEvent event = OutboxFactory.pending(eventType, routingKey, aggregateType, aggregateId, payload);
        outboxRepository.save(event);
    }
}
