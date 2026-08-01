package com.novaplay.module.game.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game-to-category association (game_category_rel, 003 §5.3.3).
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameCategoryRel {

    private Long id;
    private Long gameId;
    private Long categoryId;
}
