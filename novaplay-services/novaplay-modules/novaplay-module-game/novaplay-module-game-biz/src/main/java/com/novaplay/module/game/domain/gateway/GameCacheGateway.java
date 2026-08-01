package com.novaplay.module.game.domain.gateway;

/**
 * Cache gateway for game catalog read models.
 */
public interface GameCacheGateway {

    void evictGameList();

    void evictCategoryList();

    void evictGame(Long gameId);
}
