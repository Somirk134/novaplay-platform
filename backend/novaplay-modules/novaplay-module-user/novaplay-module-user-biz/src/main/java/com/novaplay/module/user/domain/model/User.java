package com.novaplay.module.user.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.domain.service.GrowthPolicy;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * User domain aggregate root (user_user, 003 §2.1).
 *
 * <p>Owns the user lifecycle, credit score snapshot and growth/level
 * progression. Profile, preference, real-name applies and favorites are
 * separate aggregates referencing the user by ID.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    private Long id;
    private Long accountId;
    private String userNo;
    private Nickname nickname;
    private UserStatus status;
    private boolean realNamed;
    private boolean companion;
    private boolean member;
    private String memberLevel;
    private int userLevel;
    private int growthValue;
    private CreditScore creditScore;
    private String inviteCode;
    private Long inviterUserId;
    /** Read-only creation stamp surfaced for profile display. */
    private LocalDateTime createdAt;

    /**
     * Guard used before any state-changing use case.
     */
    public void assertActive() {
        if (status == UserStatus.BANNED) {
            throw new BusinessException(UserErrorCode.USER_BANNED);
        }
        if (status == UserStatus.DEACTIVATED) {
            throw new BusinessException(UserErrorCode.USER_DEACTIVATED);
        }
    }

    public void rename(Nickname newNickname) {
        assertActive();
        this.nickname = newNickname;
    }

    /**
     * Mark real-name verification passed (idempotent).
     */
    public void markRealNamed() {
        this.realNamed = true;
    }

    /**
     * Add growth points and recompute the level through the policy.
     *
     * @return the new level when a level-up happened, {@code -1} otherwise
     */
    public int gainGrowth(int points, GrowthPolicy policy) {
        assertActive();
        this.growthValue = Math.max(0, this.growthValue + points);
        int newLevel = policy.levelFor(this.growthValue);
        if (newLevel > this.userLevel) {
            this.userLevel = newLevel;
            return newLevel;
        }
        return -1;
    }

    /**
     * 加分：increase the credit snapshot, clamped by the value object.
     */
    public void increaseCredit(int points) {
        this.creditScore = this.creditScore.increase(points);
    }

    /**
     * 扣分：decrease the credit snapshot, clamped by the value object.
     */
    public void decreaseCredit(int points) {
        this.creditScore = this.creditScore.decrease(points);
    }

    /**
     * Deactivation is final; only reachable through the cooled-down
     * deactivate apply flow.
     */
    public void deactivate() {
        this.status = UserStatus.DEACTIVATED;
    }
}
