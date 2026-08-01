package com.novaplay.module.game.api;

import com.novaplay.module.game.api.dto.GameBriefDTO;

import java.util.List;

/**
 * Read-only published API for game catalog queries.
 */
public interface GameQueryApi {

    /**
     * List all enabled games ordered by sort_order.
     */
    List<GameBriefDTO> listEnabledGames();

    /**
     * List enabled games under a category.
     */
    List<GameBriefDTO> listEnabledGamesByCategory(Long categoryId);
}
