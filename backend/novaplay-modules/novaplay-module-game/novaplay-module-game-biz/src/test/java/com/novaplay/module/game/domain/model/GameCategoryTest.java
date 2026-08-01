package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.GameCategoryStatus;
import com.novaplay.module.game.domain.model.vo.CategoryCode;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameCategoryTest {

    @Test
    @DisplayName("factory creates ENABLED category")
    void factory() {
        GameCategory category = GameCategoryFactory.create(
                CategoryCode.of("MOBA"), "MOBA", IconUrl.ofNullable(null), SortOrder.of(1));
        assertThat(category.getStatus()).isEqualTo(GameCategoryStatus.ENABLED);
        assertThat(category.getCategoryName()).isEqualTo("MOBA");
    }

    @Test
    @DisplayName("enable and disable toggle status")
    void statusToggle() {
        GameCategory category = GameCategoryFactory.create(
                CategoryCode.of("FPS"), "射击", null, SortOrder.zero());
        category.disable();
        assertThat(category.getStatus()).isEqualTo(GameCategoryStatus.DISABLED);
        category.enable();
        assertThat(category.getStatus()).isEqualTo(GameCategoryStatus.ENABLED);
    }
}
