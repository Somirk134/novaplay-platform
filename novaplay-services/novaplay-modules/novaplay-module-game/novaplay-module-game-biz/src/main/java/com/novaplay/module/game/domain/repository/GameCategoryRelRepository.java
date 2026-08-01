package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameCategoryRel;

import java.util.List;

public interface GameCategoryRelRepository {

    List<GameCategoryRel> findByGameId(Long gameId);

    List<GameCategoryRel> findByCategoryId(Long categoryId);

    boolean exists(Long gameId, Long categoryId);

    GameCategoryRel save(GameCategoryRel rel);

    void deleteByGameIdAndCategoryId(Long gameId, Long categoryId);

    void deleteByGameId(Long gameId);
}
