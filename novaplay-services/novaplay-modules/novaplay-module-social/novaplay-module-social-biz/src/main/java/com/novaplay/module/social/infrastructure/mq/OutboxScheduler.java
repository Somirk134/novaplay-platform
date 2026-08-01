package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.domain.repository.OutboxRepository;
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
public class OutboxScheduler {
    private final OutboxRepository outboxRepository;
    private final OutboxRelay outboxRelay;

    @Scheduled(fixedDelayString = "${social.outbox.poll-interval-ms:5000}")
    public void poll() {
        List<SocialOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (SocialOutboxEvent event : pending) {
            if (event.getRetryCount() >= 3) {
                continue;
            }
            outboxRelay.relay(event);
            outboxRepository.update(event);
        }
    }
}
