package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.model.vo.SortOrder;

/**
 * Factory building well-formed Game aggregates.
 */
public final class GameFactory {

    private GameFactory() {
    }

    public static Game create(GameCode gameCode, GameName gameName) {
        return Game.builder()
                .gameCode(gameCode)
                .gameName(gameName)
                .description(null)
                .hot(false)
                .newGame(false)
                .companionCount(0)
                .avgPrice(0L)
                .sortOrder(SortOrder.zero())
                .status(GameStatus.DRAFT)
                .build();
    }
}
