package com.novaplay.module.companion.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.companion.application.support.CompanionCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CompanionCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @InjectMocks private CompanionCacheGatewayImpl gateway;

    @Test
    @DisplayName("evictProfile clears profile cache")
    void evictProfile() {
        gateway.evictProfile(1L);
        verify(cacheService).delete(CompanionCacheKeys.profile(1L));
    }

    @Test
    @DisplayName("evictGame clears game cache")
    void evictGame() {
        gateway.evictGame(1L);
        verify(cacheService).delete(CompanionCacheKeys.game(1L));
    }

    @Test
    @DisplayName("evictTagDict clears tag dictionary")
    void evictTagDict() {
        gateway.evictTagDict();
        verify(cacheService).delete(CompanionCacheKeys.TAG_DICT);
    }
}
