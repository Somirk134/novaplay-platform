package com.novaplay.module.user.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure policy services: level thresholds (升级规则) and credit rules
 * (信用规则).
 */
class PolicyTest {

    private final GrowthPolicy growthPolicy = new GrowthPolicy();
    private final CreditPolicy creditPolicy = new CreditPolicy();

    @Test
    @DisplayName("levelFor maps cumulative growth onto the 10-level ladder")
    void levelFor_thresholds() {
        assertThat(growthPolicy.levelFor(0)).isEqualTo(1);
        assertThat(growthPolicy.levelFor(99)).isEqualTo(1);
        assertThat(growthPolicy.levelFor(100)).isEqualTo(2);
        assertThat(growthPolicy.levelFor(300)).isEqualTo(3);
        assertThat(growthPolicy.levelFor(10999)).isEqualTo(9);
        assertThat(growthPolicy.levelFor(11000)).isEqualTo(GrowthPolicy.MAX_LEVEL);
        assertThat(growthPolicy.levelFor(999999)).isEqualTo(GrowthPolicy.MAX_LEVEL);
    }

    @Test
    @DisplayName("growthToNextLevel counts the missing points, 0 at max level")
    void growthToNextLevel() {
        assertThat(growthPolicy.growthToNextLevel(0)).isEqualTo(100);
        assertThat(growthPolicy.growthToNextLevel(250)).isEqualTo(50);
        assertThat(growthPolicy.growthToNextLevel(11000)).isZero();
    }

    @Test
    @DisplayName("thresholdOf is 1-based and bounded")
    void thresholdOf_bounded() {
        assertThat(growthPolicy.thresholdOf(1)).isZero();
        assertThat(growthPolicy.thresholdOf(2)).isEqualTo(100);
        assertThat(growthPolicy.thresholdOf(0)).isZero();
        assertThat(growthPolicy.thresholdOf(99)).isEqualTo(11000);
    }

    @Test
    @DisplayName("real-name bonus is +10 credit per 003 §15")
    void realNameBonus() {
        assertThat(creditPolicy.realNameBonus()).isEqualTo(CreditPolicy.REAL_NAME_BONUS);
    }

    @Test
    @DisplayName("freeze is recommended at or below the 60-point threshold")
    void shouldFreeze() {
        assertThat(creditPolicy.shouldFreeze(60)).isTrue();
        assertThat(creditPolicy.shouldFreeze(30)).isTrue();
        assertThat(creditPolicy.shouldFreeze(61)).isFalse();
    }
}
