package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.GameCategoryStatus;
import com.novaplay.module.game.domain.model.vo.CategoryCode;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game category aggregate root (game_category, 003 §5.3.1).
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameCategory {

    private Long id;
    private CategoryCode categoryCode;
    private String categoryName;
    private IconUrl iconUrl;
    private SortOrder sortOrder;
    private GameCategoryStatus status;

    public void enable() {
        this.status = GameCategoryStatus.ENABLED;
    }

    public void disable() {
        this.status = GameCategoryStatus.DISABLED;
    }

    public void updateDisplay(String name, IconUrl icon, SortOrder order) {
        this.categoryName = name;
        this.iconUrl = icon;
        this.sortOrder = order;
    }
}
