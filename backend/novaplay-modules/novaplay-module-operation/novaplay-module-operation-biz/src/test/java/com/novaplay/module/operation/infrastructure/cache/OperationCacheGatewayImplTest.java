package com.novaplay.module.operation.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.operation.application.support.OperationCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OperationCacheGatewayImplTest {
    @Mock private CacheService cacheService;
    private OperationCacheGatewayImpl gateway;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { gateway = new OperationCacheGatewayImpl(cacheService); }

    @Test
    @DisplayName("evictBanner deletes cache key")
    void evictBanner() {
        gateway.evictBanner("HOME");
        verify(cacheService).delete(OperationCacheKeys.banner("HOME"));
    }
}
