package com.novaplay.module.search.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.search.application.support.SearchCacheKeys;
import com.novaplay.module.search.domain.gateway.StatisticsGateway;
import com.novaplay.module.search.domain.model.SearchStatistics;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class StatisticsGatewayImpl implements StatisticsGateway {
    private final CacheService cacheService;

    @Override
    public void put(SearchStatistics statistics) {
        cacheService.set(SearchCacheKeys.statistics(statistics.getDimension(), statistics.getKey()),
                statistics, SearchCacheKeys.STATISTICS_TTL);
    }

    @Override
    public Optional<SearchStatistics> get(String dimension, String key) {
        return cacheService.get(SearchCacheKeys.statistics(dimension, key), SearchStatistics.class);
    }

    @Override
    public void evict(String dimension, String key) {
        cacheService.delete(SearchCacheKeys.statistics(dimension, key));
    }
}
