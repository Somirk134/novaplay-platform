package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import java.time.LocalDateTime;
import java.util.List;

public interface SearchOutboxRepository {
    SearchOutboxEvent save(SearchOutboxEvent event);
    void update(SearchOutboxEvent event);
    List<SearchOutboxEvent> findPending(LocalDateTime before, int limit);
}
