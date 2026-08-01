package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.domain.service.GrowthPolicy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Behavior of the User aggregate root: lifecycle guards, renaming,
 * growth/level progression, credit clamping and deactivation.
 */
class UserTest {

    private final GrowthPolicy growthPolicy = new GrowthPolicy();

    private User activeUser() {
        return UserFactory.register(11L, "U0001", Nickname.of("Nova"), null, "INV0001");
    }

    @Test
    @DisplayName("factory provisions level 1, growth 0, credit 100, NORMAL status")
    void factory_defaults() {
        User user = UserFactory.register(11L, "U0001", Nickname.of("Nova"), 5L, "INV0002");
        assertThat(user.getAccountId()).isEqualTo(11L);
        assertThat(user.getUserNo()).isEqualTo("U0001");
        assertThat(user.getStatus()).isEqualTo(UserStatus.NORMAL);
        assertThat(user.getUserLevel()).isEqualTo(1);
        assertThat(user.getGrowthValue()).isZero();
        assertThat(user.getCreditScore().value()).isEqualTo(CreditScore.INITIAL);
        assertThat(user.isRealNamed()).isFalse();
        assertThat(user.getInviterUserId()).isEqualTo(5L);
        assertThat(user.getInviteCode()).isEqualTo("INV0002");
    }

    @Test
    @DisplayName("assertActive rejects banned and deactivated users")
    void assertActive_guards() {
        User banned = User.builder().id(1L).status(UserStatus.BANNED).build();
        BusinessException bannedEx = assertThrows(BusinessException.class, banned::assertActive);
        assertThat(bannedEx.getCode()).isEqualTo(UserErrorCode.USER_BANNED.getCode());

        User deactivated = User.builder().id(1L).status(UserStatus.DEACTIVATED).build();
        BusinessException deactivatedEx = assertThrows(BusinessException.class, deactivated::assertActive);
        assertThat(deactivatedEx.getCode()).isEqualTo(UserErrorCode.USER_DEACTIVATED.getCode());
    }

    @Test
    @DisplayName("rename swaps the nickname on an active user")
    void rename_swapsNickname() {
        User user = activeUser();
        user.rename(Nickname.of("Play"));
        assertThat(user.getNickname().value()).isEqualTo("Play");
    }

    @Test
    @DisplayName("gainGrowth returns the new level on level-up and -1 otherwise")
    void gainGrowth_levelProgression() {
        User user = activeUser();
        assertThat(user.gainGrowth(50, growthPolicy)).isEqualTo(-1);
        assertThat(user.getGrowthValue()).isEqualTo(50);

        assertThat(user.gainGrowth(50, growthPolicy)).isEqualTo(2);
        assertThat(user.getUserLevel()).isEqualTo(2);
    }

    @Test
    @DisplayName("gainGrowth never lets the growth value drop below zero")
    void gainGrowth_clampsAtZero() {
        User user = activeUser();
        user.gainGrowth(-100, growthPolicy);
        assertThat(user.getGrowthValue()).isZero();
        assertThat(user.getUserLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("credit changes go through the clamped value object")
    void creditChanges_clamped() {
        User user = activeUser();
        user.increaseCredit(150);
        assertThat(user.getCreditScore().value()).isEqualTo(CreditScore.MAX);
        user.decreaseCredit(500);
        assertThat(user.getCreditScore().value()).isEqualTo(CreditScore.MIN);
    }

    @Test
    @DisplayName("markRealNamed and deactivate flip the aggregate state")
    void stateTransitions() {
        User user = activeUser();
        user.markRealNamed();
        assertThat(user.isRealNamed()).isTrue();

        user.deactivate();
        assertThat(user.getStatus()).isEqualTo(UserStatus.DEACTIVATED);
        assertThrows(BusinessException.class, user::assertActive);
    }
}
