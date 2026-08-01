package com.novaplay.module.game.config;

import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.model.GameCategoryRel;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Optional;

/**
 * No-op persistence beans for the standalone profile (no DataSource).
 */
@Configuration
@Profile("standalone")
public class StandaloneGamePersistenceConfiguration {

    @Bean
    public GameRepository gameRepository() {
        return new GameRepository() {
            @Override
            public Optional<Game> findById(Long id) {
                return Optional.empty();
            }

            @Override
            public Optional<Game> findByCode(String gameCode) {
                return Optional.empty();
            }

            @Override
            public boolean existsByCode(String gameCode) {
                return false;
            }

            @Override
            public List<Game> findByStatus(com.novaplay.module.game.domain.enums.GameStatus status) {
                return List.of();
            }

            @Override
            public Game save(Game game) {
                return game;
            }

            @Override
            public void update(Game game) {
            }
        };
    }

    @Bean
    public GameCategoryRepository gameCategoryRepository() {
        return new GameCategoryRepository() {
            @Override
            public Optional<GameCategory> findById(Long id) {
                return Optional.empty();
            }

            @Override
            public Optional<GameCategory> findByCode(String categoryCode) {
                return Optional.empty();
            }

            @Override
            public boolean existsByCode(String categoryCode) {
                return false;
            }

            @Override
            public List<GameCategory> findAll() {
                return List.of();
            }

            @Override
            public GameCategory save(GameCategory category) {
                return category;
            }

            @Override
            public void update(GameCategory category) {
            }
        };
    }

    @Bean
    public GameCategoryRelRepository gameCategoryRelRepository() {
        return new GameCategoryRelRepository() {
            @Override
            public List<GameCategoryRel> findByGameId(Long gameId) {
                return List.of();
            }

            @Override
            public List<GameCategoryRel> findByCategoryId(Long categoryId) {
                return List.of();
            }

            @Override
            public boolean exists(Long gameId, Long categoryId) {
                return false;
            }

            @Override
            public GameCategoryRel save(GameCategoryRel rel) {
                return rel;
            }

            @Override
            public void deleteByGameIdAndCategoryId(Long gameId, Long categoryId) {
            }

            @Override
            public void deleteByGameId(Long gameId) {
            }
        };
    }
}
