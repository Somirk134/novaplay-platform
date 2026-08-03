package com.novaplay.module.game.domain.repository;

import com.novaplay.module.game.domain.enums.GameStatus;

/** 管理端游戏检索条件。 */
public record GameSearchCriteria(
        Long gameId,
        String gameCode,
        String gameName,
        GameStatus status,
        Boolean hot,
        Boolean newGame) {
}
