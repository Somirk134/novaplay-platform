package com.novaplay.module.studio.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.studio.application.support.StudioCacheKeys;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudioCacheGatewayImpl implements StudioCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictDetail(Long studioId) {
        cacheService.delete(StudioCacheKeys.detail(studioId));
    }

    @Override
    public void evictMember(Long studioId) {
        cacheService.delete(StudioCacheKeys.member(studioId));
    }

    @Override
    public void evictNotice(Long studioId) {
        cacheService.delete(StudioCacheKeys.notice(studioId));
    }

    @Override
    public void evictStatistics(Long studioId) {
        cacheService.delete(StudioCacheKeys.statistics(studioId));
    }

    @Override
    public void evictRecommend() {
        cacheService.delete(StudioCacheKeys.RECOMMEND);
    }

    @Override
    public void evictHot() {
        cacheService.delete(StudioCacheKeys.HOT);
    }
}
