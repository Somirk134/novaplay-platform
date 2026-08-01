package com.novaplay.module.game.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.model.GameCategoryRel;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameRepository;

import java.util.List;

/**
 * Catalog operations: category assignment and enabled-game filtering.
 */
public class GameCatalogDomainService {

    private final GameRepository gameRepository;
    private final GameCategoryRepository categoryRepository;
    private final GameCategoryRelRepository categoryRelRepository;

    public GameCatalogDomainService(GameRepository gameRepository,
                                    GameCategoryRepository categoryRepository,
                                    GameCategoryRelRepository categoryRelRepository) {
        this.gameRepository = gameRepository;
        this.categoryRepository = categoryRepository;
        this.categoryRelRepository = categoryRelRepository;
    }

    public Game requireGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new BusinessException(GameErrorCode.GAME_NOT_FOUND));
    }

    public GameCategory requireCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(GameErrorCode.CATEGORY_NOT_FOUND));
    }

    public List<Game> listEnabledGames() {
        return gameRepository.findByStatus(GameStatus.ENABLED);
    }

    public void assignCategory(Long gameId, Long categoryId) {
        requireGame(gameId);
        requireCategory(categoryId);
        if (categoryRelRepository.exists(gameId, categoryId)) {
            throw new BusinessException(GameErrorCode.CATEGORY_REL_EXISTS);
        }
        categoryRelRepository.save(GameCategoryRel.builder()
                .gameId(gameId)
                .categoryId(categoryId)
                .build());
    }

    public void unassignCategory(Long gameId, Long categoryId) {
        categoryRelRepository.deleteByGameIdAndCategoryId(gameId, categoryId);
    }

    public List<Long> categoryIdsOfGame(Long gameId) {
        return categoryRelRepository.findByGameId(gameId).stream()
                .map(GameCategoryRel::getCategoryId)
                .toList();
    }
}
