package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.model.GameHero;

import java.util.List;
import java.util.Optional;

public interface GameHeroRepository {

    Optional<GameHero> findById(Long id);

    List<GameHero> findByGameId(Long gameId);

    GameHero save(GameHero hero);

    void update(GameHero hero);

    void deleteById(Long id);
}
