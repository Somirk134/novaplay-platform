package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingOutboxScheduler {
    private final OutboxRepository outboxRepository;
    private final MarketingOutboxRelay outboxRelay;

    @Scheduled(fixedDelayString = "${marketing.outbox.poll-interval-ms:5000}")
    public void poll() {
        List<MarketingOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (MarketingOutboxEvent event : pending) {
            if (event.getRetryCount() >= 3) continue;
            outboxRelay.relay(event);
            outboxRepository.update(event);
        }
    }
}
