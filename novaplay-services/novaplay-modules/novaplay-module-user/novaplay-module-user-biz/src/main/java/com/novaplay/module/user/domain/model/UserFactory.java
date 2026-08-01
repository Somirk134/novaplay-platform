package com.novaplay.module.user.domain.model;

import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.model.vo.Nickname;

/**
 * Factory building well-formed User aggregates.
 *
 * <p>Registration is driven by the identity domain's AccountRegistered
 * event: the account is created first, then the user domain provisions
 * the user row referencing it by account_id (003 §14 注册流程).
 */
public final class UserFactory {

    private UserFactory() {
    }

    /**
     * Provision a brand-new user for a freshly registered account with
     * platform defaults: level 1, growth 0, initial credit 100.
     */
    public static User register(Long accountId, String userNo, Nickname nickname,
                                Long inviterUserId, String inviteCode) {
        return User.builder()
                .accountId(accountId)
                .userNo(userNo)
                .nickname(nickname)
                .status(UserStatus.NORMAL)
                .realNamed(false)
                .companion(false)
                .member(false)
                .userLevel(1)
                .growthValue(0)
                .creditScore(CreditScore.initial())
                .inviteCode(inviteCode)
                .inviterUserId(inviterUserId)
                .build();
    }
}
