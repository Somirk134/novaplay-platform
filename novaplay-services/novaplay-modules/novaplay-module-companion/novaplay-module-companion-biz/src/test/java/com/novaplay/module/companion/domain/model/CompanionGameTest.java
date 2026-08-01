package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.GameBindStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CompanionGameTest {

    @Test
    @DisplayName("bind creates PENDING game")
    void bind() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        assertThat(game.getStatus()).isEqualTo(GameBindStatus.PENDING);
        assertThat(game.getGameName()).isEqualTo("英雄联盟");
    }

    @Test
    @DisplayName("certify activates game binding")
    void certify() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        game.certify(LocalDateTime.now(), LocalDateTime.now().plusMonths(6));
        assertThat(game.isCertified()).isTrue();
    }

    @Test
    @DisplayName("bind area rank hero position")
    void bindings() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        game.bindArea(GameArea.bind(1L, 1L, 10L, 100L, "wx", "微信区"));
        game.bindRank(GameRank.bind(1L, 1L, 10L, 200L, "王者", 100));
        game.bindHero(GameHero.bind(1L, 1L, 10L, 300L, "亚索"));
        game.bindPosition(GamePosition.bind(1L, 1L, 10L, 400L, "mid", "中路"));
        assertThat(game.areas()).hasSize(1);
        assertThat(game.ranks()).hasSize(1);
        assertThat(game.heroes()).hasSize(1);
        assertThat(game.positions()).hasSize(1);
    }

    @Test
    @DisplayName("submit skill certification")
    void skill() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        CompanionSkill skill = CompanionSkill.submit(1L, 1L, 10L, new BigDecimal("65.5"), 1000);
        game.submitSkill(skill);
        assertThat(game.getSkill()).isNotNull();
        assertThat(game.getSkill().getTotalGames()).isEqualTo(1000);
    }
}
