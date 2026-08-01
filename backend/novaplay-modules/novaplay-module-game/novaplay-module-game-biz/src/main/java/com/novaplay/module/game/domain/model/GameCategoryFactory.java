package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.GameCategoryStatus;
import com.novaplay.module.game.domain.model.vo.CategoryCode;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;

/**
 * Factory building well-formed GameCategory aggregates.
 */
public final class GameCategoryFactory {

    private GameCategoryFactory() {
    }

    public static GameCategory create(CategoryCode categoryCode, String categoryName, IconUrl iconUrl,
                                      SortOrder sortOrder) {
        return GameCategory.builder()
                .categoryCode(categoryCode)
                .categoryName(categoryName)
                .iconUrl(iconUrl)
                .sortOrder(sortOrder)
                .status(GameCategoryStatus.ENABLED)
                .build();
    }
}
