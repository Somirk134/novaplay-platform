package com.novaplay.module.game.domain.specification;

import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;

/**
 * Specification for catalog-visible games.
 */
public final class EnabledGameSpecification {

    private EnabledGameSpecification() {
    }

    public static boolean isSatisfiedBy(Game game) {
        return game != null && game.getStatus() == GameStatus.ENABLED;
    }
}
