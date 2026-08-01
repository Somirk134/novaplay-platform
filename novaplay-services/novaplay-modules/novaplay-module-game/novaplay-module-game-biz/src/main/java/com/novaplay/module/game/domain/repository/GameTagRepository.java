package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameTag;

import java.util.List;
import java.util.Optional;

public interface GameTagRepository {

    Optional<GameTag> findById(Long id);

    List<GameTag> findByGameId(Long gameId);

    GameTag save(GameTag tag);

    void update(GameTag tag);

    void deleteById(Long id);
}
