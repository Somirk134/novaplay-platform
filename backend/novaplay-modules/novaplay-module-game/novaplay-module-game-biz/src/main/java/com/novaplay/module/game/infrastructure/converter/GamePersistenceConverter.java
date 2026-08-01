package com.novaplay.module.game.infrastructure.converter;

import com.novaplay.module.game.domain.enums.GameCategoryStatus;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.model.GameCategoryRel;
import com.novaplay.module.game.domain.model.vo.CategoryCode;
import com.novaplay.module.game.domain.model.vo.CoverUrl;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameCategoryDO;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameCategoryRelDO;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameGameDO;

/**
 * DO ↔ domain mapping for MySQL-backed game entities.
 */
public final class GamePersistenceConverter {

    private GamePersistenceConverter() {
    }

    public static Game toGameDomain(GameGameDO d) {
        return Game.builder()
                .id(d.getId())
                .gameCode(GameCode.of(d.getGameCode()))
                .gameName(GameName.of(d.getGameName()))
                .iconUrl(IconUrl.ofNullable(d.getIconUrl()))
                .coverUrl(CoverUrl.ofNullable(d.getCoverUrl()))
                .description(d.getDescription())
                .hot(Boolean.TRUE.equals(d.getIsHot()))
                .newGame(Boolean.TRUE.equals(d.getIsNew()))
                .companionCount(d.getCompanionCount() == null ? 0 : d.getCompanionCount())
                .avgPrice(d.getAvgPrice() == null ? 0L : d.getAvgPrice())
                .sortOrder(SortOrder.of(d.getSortOrder() == null ? 0 : d.getSortOrder()))
                .status(GameStatus.valueOf(d.getStatus()))
                .build();
    }

    public static GameGameDO toGameDO(Game game) {
        GameGameDO d = new GameGameDO();
        d.setGameCode(game.getGameCode().value());
        d.setGameName(game.getGameName().value());
        d.setIconUrl(game.getIconUrl() != null ? game.getIconUrl().value() : null);
        d.setCoverUrl(game.getCoverUrl() != null ? game.getCoverUrl().value() : null);
        d.setDescription(game.getDescription());
        d.setIsHot(game.isHot());
        d.setIsNew(game.isNewGame());
        d.setCompanionCount(game.getCompanionCount());
        d.setAvgPrice(game.getAvgPrice());
        d.setSortOrder(game.getSortOrder().value());
        d.setStatus(game.getStatus().name());
        return d;
    }

    public static GameCategory toCategoryDomain(GameCategoryDO d) {
        return GameCategory.builder()
                .id(d.getId())
                .categoryCode(CategoryCode.of(d.getCategoryCode()))
                .categoryName(d.getCategoryName())
                .iconUrl(IconUrl.ofNullable(d.getIconUrl()))
                .sortOrder(SortOrder.of(d.getSortOrder() == null ? 0 : d.getSortOrder()))
                .status(GameCategoryStatus.valueOf(d.getStatus()))
                .build();
    }

    public static GameCategoryDO toCategoryDO(GameCategory category) {
        GameCategoryDO d = new GameCategoryDO();
        d.setCategoryCode(category.getCategoryCode().value());
        d.setCategoryName(category.getCategoryName());
        d.setIconUrl(category.getIconUrl() != null ? category.getIconUrl().value() : null);
        d.setSortOrder(category.getSortOrder().value());
        d.setStatus(category.getStatus().name());
        return d;
    }

    public static GameCategoryRel toCategoryRelDomain(GameCategoryRelDO d) {
        return GameCategoryRel.builder()
                .id(d.getId())
                .gameId(d.getGameId())
                .categoryId(d.getCategoryId())
                .build();
    }

    public static GameCategoryRelDO toCategoryRelDO(GameCategoryRel rel) {
        GameCategoryRelDO d = new GameCategoryRelDO();
        d.setGameId(rel.getGameId());
        d.setCategoryId(rel.getCategoryId());
        return d;
    }
}
