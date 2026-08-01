package com.novaplay.module.game.domain.gateway;

import com.novaplay.module.game.domain.model.Game;

import java.util.List;

/**
 * Elasticsearch search port for game catalog (interface only, no implementation).
 */
public interface GameSearchGateway {

    void index(Game game);

    void remove(Long gameId);

    List<Long> search(String keyword, int limit);
}
