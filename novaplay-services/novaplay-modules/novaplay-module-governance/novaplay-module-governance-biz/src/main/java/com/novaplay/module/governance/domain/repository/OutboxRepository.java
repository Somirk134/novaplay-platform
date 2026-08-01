package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.GovOutboxEvent;

import java.time.LocalDateTime;
import java.util.List;

public interface OutboxRepository {
    GovOutboxEvent save(GovOutboxEvent event);
    void update(GovOutboxEvent event);
    List<GovOutboxEvent> findPending(LocalDateTime before, int limit);
}
