package com.novaplay.module.companion.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.companion.application.support.CompanionCacheKeys;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompanionCacheGatewayImpl implements CompanionCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictProfile(Long companionId) {
        cacheService.delete(CompanionCacheKeys.profile(companionId));
    }

    @Override
    public void evictGame(Long companionId) {
        cacheService.delete(CompanionCacheKeys.game(companionId));
    }

    @Override
    public void evictPrice(Long serviceId) {
        cacheService.delete(CompanionCacheKeys.price(serviceId));
    }

    @Override
    public void evictSchedule(Long companionId) {
        cacheService.delete(CompanionCacheKeys.schedule(companionId));
    }

    @Override
    public void evictOnline(Long companionId) {
        cacheService.delete(CompanionCacheKeys.online(companionId));
    }

    @Override
    public void evictAccept(Long companionId) {
        cacheService.delete(CompanionCacheKeys.accept(companionId));
    }

    @Override
    public void evictStatistics(Long companionId) {
        cacheService.delete(CompanionCacheKeys.statistics(companionId));
    }

    @Override
    public void evictTagDict() {
        cacheService.delete(CompanionCacheKeys.TAG_DICT);
    }
}
