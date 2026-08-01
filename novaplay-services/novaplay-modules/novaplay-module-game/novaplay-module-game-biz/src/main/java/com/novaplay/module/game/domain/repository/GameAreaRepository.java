package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameArea;

import java.util.List;
import java.util.Optional;

public interface GameAreaRepository {

    Optional<GameArea> findById(Long id);

    List<GameArea> findByGameId(Long gameId);

    GameArea save(GameArea area);

    void update(GameArea area);

    void deleteById(Long id);
}
