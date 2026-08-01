package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameVersion;

import java.util.List;
import java.util.Optional;

public interface GameVersionRepository {

    Optional<GameVersion> findById(Long id);

    List<GameVersion> findByGameId(Long gameId);

    GameVersion save(GameVersion version);

    void update(GameVersion version);

    void deleteById(Long id);
}
