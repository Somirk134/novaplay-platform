package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.OperationOutboxEvent;
import java.time.LocalDateTime;
import java.util.List;

public interface OutboxRepository {
    OperationOutboxEvent save(OperationOutboxEvent event);
    void update(OperationOutboxEvent event);
    List<OperationOutboxEvent> findPending(LocalDateTime before, int limit);
}
