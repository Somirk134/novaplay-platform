package com.novaplay.module.user.domain.service;

/**
 * Credit scoring rules (信用规则).
 *
 * <p>Pure domain service. The user aggregate holds the score snapshot;
 * detailed rule evaluation and the authoritative credit ledger belong to
 * the governance domain (gov_credit_score / gov_credit_log).
 */
public class CreditPolicy {

    /** 003 §15: RealNameVerified 事件 → 信用分 +10. */
    public static final int REAL_NAME_BONUS = 10;

    /** Score at or below which the credit is considered frozen-worthy. */
    public static final int FREEZE_THRESHOLD = 60;

    public int realNameBonus() {
        return REAL_NAME_BONUS;
    }

    /**
     * Whether the score is low enough that freezing is recommended.
     */
    public boolean shouldFreeze(int creditScore) {
        return creditScore <= FREEZE_THRESHOLD;
    }
}
