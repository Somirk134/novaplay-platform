package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameConfiguration;

import java.util.List;
import java.util.Optional;

public interface GameConfigurationRepository {

    Optional<GameConfiguration> findById(Long id);

    Optional<GameConfiguration> findByGameId(Long gameId);

    List<GameConfiguration> findAllByGameId(Long gameId);

    GameConfiguration save(GameConfiguration configuration);

    void update(GameConfiguration configuration);

    void deleteById(Long id);
}
