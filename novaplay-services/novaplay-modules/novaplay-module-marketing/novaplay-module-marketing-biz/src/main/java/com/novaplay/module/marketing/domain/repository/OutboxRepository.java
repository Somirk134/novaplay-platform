package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;

import java.time.LocalDateTime;
import java.util.List;

public interface OutboxRepository {

    MarketingOutboxEvent save(MarketingOutboxEvent event);

    void update(MarketingOutboxEvent event);

    List<MarketingOutboxEvent> findPending(LocalDateTime before, int limit);
}
