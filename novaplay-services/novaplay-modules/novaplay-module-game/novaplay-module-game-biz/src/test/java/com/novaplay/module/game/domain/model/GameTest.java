package com.novaplay.module.game.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.vo.CoverUrl;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {

    private Game draftGame() {
        return GameFactory.create(GameCode.of("lol"), GameName.of("英雄联盟"));
    }

    @Test
    @DisplayName("factory creates DRAFT game with defaults")
    void factory_defaults() {
        Game game = draftGame();
        assertThat(game.getStatus()).isEqualTo(GameStatus.DRAFT);
        assertThat(game.getSortOrder().value()).isZero();
        assertThat(game.isHot()).isFalse();
        assertThat(game.getCompanionCount()).isZero();
    }

    @Test
    @DisplayName("publish transitions DRAFT to ENABLED")
    void publish() {
        Game game = draftGame();
        game.publish();
        assertThat(game.getStatus()).isEqualTo(GameStatus.ENABLED);
    }

    @Test
    @DisplayName("enable from DISABLED")
    void enable_fromDisabled() {
        Game game = Game.builder()
                .gameCode(GameCode.of("lol"))
                .gameName(GameName.of("英雄联盟"))
                .sortOrder(SortOrder.zero())
                .status(GameStatus.DISABLED)
                .build();
        game.enable();
        assertThat(game.getStatus()).isEqualTo(GameStatus.ENABLED);
    }

    @Test
    @DisplayName("disable only from ENABLED")
    void disable() {
        Game game = draftGame();
        game.publish();
        game.disable();
        assertThat(game.getStatus()).isEqualTo(GameStatus.DISABLED);

        BusinessException ex = assertThrows(BusinessException.class, draftGame()::disable);
        assertThat(ex.getCode()).isEqualTo(GameErrorCode.INVALID_GAME_STATUS.getCode());
    }

    @Test
    @DisplayName("offline only from ENABLED")
    void offline() {
        Game game = draftGame();
        game.publish();
        game.offline();
        assertThat(game.getStatus()).isEqualTo(GameStatus.OFFLINE);
    }

    @Test
    @DisplayName("update display info")
    void updateDisplayInfo() {
        Game game = draftGame();
        game.updateDisplayInfo(GameName.of("新名称"), "描述", true, true);
        assertThat(game.getGameName().value()).isEqualTo("新名称");
        assertThat(game.getDescription()).isEqualTo("描述");
        assertThat(game.isHot()).isTrue();
        assertThat(game.isNewGame()).isTrue();
    }

    @Test
    @DisplayName("update icon and cover")
    void updateMedia() {
        Game game = draftGame();
        game.updateIcon(IconUrl.ofNullable("https://cdn/icon.png"));
        game.updateCover(CoverUrl.ofNullable("https://cdn/cover.png"));
        assertThat(game.getIconUrl().value()).contains("icon.png");
        assertThat(game.getCoverUrl().value()).contains("cover.png");
    }

    @Test
    @DisplayName("switch version and configuration references")
    void extensionReferences() {
        Game game = draftGame();
        game.switchVersion(99L);
        game.updateConfiguration(88L);
        assertThat(game.getCurrentVersionId()).isEqualTo(99L);
        assertThat(game.getConfigurationId()).isEqualTo(88L);
    }
}
