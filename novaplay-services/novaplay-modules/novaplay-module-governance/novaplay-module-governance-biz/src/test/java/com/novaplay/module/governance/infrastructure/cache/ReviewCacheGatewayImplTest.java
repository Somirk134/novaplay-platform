package com.novaplay.module.governance.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.governance.application.support.ReviewCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReviewCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @InjectMocks private ReviewCacheGatewayImpl gateway;

    @Test
    @DisplayName("evictDetail clears detail cache")
    void evictDetail() {
        gateway.evictDetail(1L);
        verify(cacheService).delete(ReviewCacheKeys.detail(1L));
    }

    @Test
    @DisplayName("evictStatistics clears statistics cache")
    void evictStatistics() {
        gateway.evictStatistics("COMPANION", 20L);
        verify(cacheService).delete(ReviewCacheKeys.statistics("COMPANION", 20L));
    }

    @Test
    @DisplayName("evictLike clears like cache")
    void evictLike() {
        gateway.evictLike(1L, 10L);
        verify(cacheService).delete(ReviewCacheKeys.likeCount(1L));
        verify(cacheService).delete(ReviewCacheKeys.likeUser(10L));
    }
}
