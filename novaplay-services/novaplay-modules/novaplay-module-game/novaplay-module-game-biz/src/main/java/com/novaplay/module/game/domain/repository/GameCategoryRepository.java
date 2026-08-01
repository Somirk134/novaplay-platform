package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameCategory;

import java.util.List;
import java.util.Optional;

public interface GameCategoryRepository {

    Optional<GameCategory> findById(Long id);

    Optional<GameCategory> findByCode(String categoryCode);

    boolean existsByCode(String categoryCode);

    List<GameCategory> findAll();

    GameCategory save(GameCategory category);

    void update(GameCategory category);
}
