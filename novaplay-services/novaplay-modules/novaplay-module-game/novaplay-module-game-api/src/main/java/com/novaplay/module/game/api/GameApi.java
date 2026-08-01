package com.novaplay.module.game.api;

import com.novaplay.module.game.api.dto.GameDTO;

import java.util.Optional;

/**
 * Published API of the game domain for cross-module lookups.
 */
public interface GameApi {

    /**
     * Query a game snapshot by game ID.
     */
    Optional<GameDTO> getGame(Long gameId);

    /**
     * Query a game snapshot by business code.
     */
    Optional<GameDTO> getGameByCode(String gameCode);

    /**
     * Whether the game exists and is in ENABLED status.
     */
    boolean isEnabled(Long gameId);
}
