package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameRank;

import java.util.List;
import java.util.Optional;

public interface GameRankRepository {

    Optional<GameRank> findById(Long id);

    List<GameRank> findByGameId(Long gameId);

    GameRank save(GameRank rank);

    void update(GameRank rank);

    void deleteById(Long id);
}
