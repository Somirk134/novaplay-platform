package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GamePosition;

import java.util.List;
import java.util.Optional;

public interface GamePositionRepository {

    Optional<GamePosition> findById(Long id);

    List<GamePosition> findByGameId(Long gameId);

    GamePosition save(GamePosition position);

    void update(GamePosition position);

    void deleteById(Long id);
}
