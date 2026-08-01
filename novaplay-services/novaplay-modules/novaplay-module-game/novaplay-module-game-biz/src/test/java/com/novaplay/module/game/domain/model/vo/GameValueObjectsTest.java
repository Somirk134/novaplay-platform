package com.novaplay.module.game.domain.model.vo;

import com.novaplay.common.exception.ParameterException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameValueObjectsTest {

    @Test
    @DisplayName("GameCode validates format")
    void gameCode() {
        assertThat(GameCode.of("lol-01").value()).isEqualTo("lol-01");
        assertThrows(ParameterException.class, () -> GameCode.of(" "));
        assertThrows(ParameterException.class, () -> GameCode.of("bad code!"));
    }

    @Test
    @DisplayName("GameName trims and validates length")
    void gameName() {
        assertThat(GameName.of("  英雄联盟  ").value()).isEqualTo("英雄联盟");
        assertThrows(ParameterException.class, () -> GameName.of(""));
    }

    @Test
    @DisplayName("SortOrder rejects negative values")
    void sortOrder() {
        assertThat(SortOrder.of(10).value()).isEqualTo(10);
        assertThrows(ParameterException.class, () -> SortOrder.of(-1));
    }

    @Test
    @DisplayName("IconUrl and CoverUrl allow null")
    void urls() {
        assertThat(IconUrl.ofNullable(null)).isNull();
        assertThat(CoverUrl.ofNullable("https://cdn/a.png").value()).contains("a.png");
    }
}
