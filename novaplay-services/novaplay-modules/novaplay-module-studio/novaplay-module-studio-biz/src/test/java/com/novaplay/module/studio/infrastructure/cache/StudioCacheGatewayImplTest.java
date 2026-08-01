package com.novaplay.module.studio.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.studio.application.support.StudioCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StudioCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @InjectMocks private StudioCacheGatewayImpl gateway;

    @Test
    @DisplayName("evictDetail clears detail cache")
    void evictDetail() {
        gateway.evictDetail(1L);
        verify(cacheService).delete(StudioCacheKeys.detail(1L));
    }

    @Test
    @DisplayName("evictMember clears member cache")
    void evictMember() {
        gateway.evictMember(1L);
        verify(cacheService).delete(StudioCacheKeys.member(1L));
    }

    @Test
    @DisplayName("evictHot clears hot list cache")
    void evictHot() {
        gateway.evictHot();
        verify(cacheService).delete(StudioCacheKeys.HOT);
    }
}
