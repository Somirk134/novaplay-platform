package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import com.novaplay.module.search.domain.repository.SearchOutboxRepository;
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
public class SearchOutboxScheduler {
    private final SearchOutboxRepository outboxRepository;
    private final SearchOutboxRelay outboxRelay;

    @Scheduled(fixedDelayString = "${search.outbox.poll-interval-ms:5000}")
    public void poll() {
        List<SearchOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (SearchOutboxEvent event : pending) {
            outboxRelay.relay(event);
            outboxRepository.update(event);
        }
    }
}
