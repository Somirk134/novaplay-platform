package com.novaplay.module.search.domain.gateway;

import com.novaplay.module.search.domain.model.SearchStatistics;
import java.util.Optional;

public interface StatisticsGateway {
    void put(SearchStatistics statistics);
    Optional<SearchStatistics> get(String dimension, String key);
    void evict(String dimension, String key);
}
