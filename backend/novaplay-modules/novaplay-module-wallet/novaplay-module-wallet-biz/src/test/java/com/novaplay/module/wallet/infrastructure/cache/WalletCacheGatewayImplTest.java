package com.novaplay.module.wallet.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.wallet.application.support.WalletCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WalletCacheGatewayImplTest {
    @Mock private CacheService cacheService;
    private WalletCacheGatewayImpl gateway;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { gateway = new WalletCacheGatewayImpl(cacheService); }

    @Test
    @DisplayName("evictBalance deletes cache key")
    void evictBalance() {
        gateway.evictBalance(1L);
        verify(cacheService).delete(WalletCacheKeys.balance(1L));
    }
}
