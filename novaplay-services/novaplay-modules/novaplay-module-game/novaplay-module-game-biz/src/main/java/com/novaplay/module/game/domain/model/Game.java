package com.novaplay.module.game.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.vo.CoverUrl;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Game aggregate root (game_game, 003 §5.3.2).
 *
 * <p>Extension references (currentVersionId, configurationId) are design gaps:
 * no matching columns in the frozen schema; held in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Game {

    private Long id;
    private GameCode gameCode;
    private GameName gameName;
    private IconUrl iconUrl;
    private CoverUrl coverUrl;
    private String description;
    private boolean hot;
    private boolean newGame;
    private int companionCount;
    private long avgPrice;
    private SortOrder sortOrder;
    private GameStatus status;
  /** In-memory extension reference; no DB column (design gap). */
    private Long currentVersionId;
  /** In-memory extension reference; no DB column (design gap). */
    private Long configurationId;

    public void enable() {
        if (status != GameStatus.DISABLED && status != GameStatus.DRAFT) {
            throw new BusinessException(GameErrorCode.INVALID_GAME_STATUS);
        }
        this.status = GameStatus.ENABLED;
    }

    public void disable() {
        if (status != GameStatus.ENABLED) {
            throw new BusinessException(GameErrorCode.INVALID_GAME_STATUS);
        }
        this.status = GameStatus.DISABLED;
    }

    public void updateDisplayInfo(GameName name, String description, boolean hot, boolean newGame) {
        this.gameName = name;
        this.description = description;
        this.hot = hot;
        this.newGame = newGame;
    }

    public void updateSortOrder(SortOrder order) {
        this.sortOrder = order;
    }

    public void updateStatus(GameStatus newStatus) {
        if (newStatus == null) {
            throw new BusinessException(GameErrorCode.INVALID_GAME_STATUS);
        }
        this.status = newStatus;
    }

    public void updateIcon(IconUrl icon) {
        this.iconUrl = icon;
    }

    public void updateCover(CoverUrl cover) {
        this.coverUrl = cover;
    }

    public void updateConfiguration(Long configurationId) {
        this.configurationId = configurationId;
    }

    public void switchVersion(Long versionId) {
        this.currentVersionId = versionId;
    }

    public void publish() {
        if (status != GameStatus.DRAFT) {
            throw new BusinessException(GameErrorCode.INVALID_GAME_STATUS);
        }
        this.status = GameStatus.ENABLED;
    }

    public void offline() {
        if (status != GameStatus.ENABLED) {
            throw new BusinessException(GameErrorCode.INVALID_GAME_STATUS);
        }
        this.status = GameStatus.OFFLINE;
    }

    public boolean isEnabled() {
        return status == GameStatus.ENABLED;
    }
}
