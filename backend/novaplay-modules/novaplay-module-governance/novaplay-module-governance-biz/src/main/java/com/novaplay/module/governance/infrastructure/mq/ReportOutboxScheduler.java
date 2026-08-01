package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.repository.OutboxRepository;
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
public class ReportOutboxScheduler {

    private final OutboxRepository outboxRepository;
    private final ReportOutboxRelay reportOutboxRelay;

    @Scheduled(fixedDelayString = "${governance.outbox.poll-interval-ms:5000}")
    public void poll() {
        List<GovOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (GovOutboxEvent event : pending) {
            if (event.getRetryCount() >= 3) {
                continue;
            }
            reportOutboxRelay.relay(event);
            outboxRepository.update(event);
        }
    }
}
