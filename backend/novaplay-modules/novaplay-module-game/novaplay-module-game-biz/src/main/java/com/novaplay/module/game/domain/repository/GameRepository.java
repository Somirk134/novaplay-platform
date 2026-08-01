package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    Optional<Game> findById(Long id);

    Optional<Game> findByCode(String gameCode);

    boolean existsByCode(String gameCode);

    List<Game> findByStatus(GameStatus status);

    Game save(Game game);

    void update(Game game);
}
