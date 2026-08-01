package com.novaplay.module.game.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.game.application.support.GameCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GameCacheGatewayImplTest {

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private GameCacheGatewayImpl gateway;

    @Test
    @DisplayName("evictGame clears detail and list caches")
    void evictGame() {
        gateway.evictGame(1L);
        verify(cacheService).delete(GameCacheKeys.gameDetail(1L));
        verify(cacheService).delete(GameCacheKeys.GAME_LIST);
        verify(cacheService).delete(GameCacheKeys.GAME_HOT);
    }

    @Test
    @DisplayName("evictCategoryList clears category cache")
    void evictCategoryList() {
        gateway.evictCategoryList();
        verify(cacheService).delete(GameCacheKeys.CATEGORY_LIST);
    }
}
