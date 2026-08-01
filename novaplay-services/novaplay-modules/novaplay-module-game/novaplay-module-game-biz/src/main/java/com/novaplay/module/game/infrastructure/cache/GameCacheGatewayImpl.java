package com.novaplay.module.game.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.game.application.support.GameCacheKeys;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameCacheGatewayImpl implements GameCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictGameList() {
        cacheService.delete(GameCacheKeys.GAME_LIST);
        cacheService.delete(GameCacheKeys.GAME_HOT);
    }

    @Override
    public void evictCategoryList() {
        cacheService.delete(GameCacheKeys.CATEGORY_LIST);
    }

    @Override
    public void evictGame(Long gameId) {
        cacheService.delete(GameCacheKeys.gameDetail(gameId));
        evictGameList();
    }
}
