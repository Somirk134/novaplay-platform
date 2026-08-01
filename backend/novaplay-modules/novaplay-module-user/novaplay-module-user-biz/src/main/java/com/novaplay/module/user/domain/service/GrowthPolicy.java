package com.novaplay.module.user.domain.service;

/**
 * Growth / level progression policy (升级规则).
 *
 * <p>Pure domain service. Levels are derived from the cumulative growth
 * value in user_user.growth_value; thresholds are cumulative growth
 * required to reach each level (index 0 = level 1).
 */
public class GrowthPolicy {

    /** Cumulative growth required for levels 1..10. */
    private static final int[] LEVEL_THRESHOLDS = {
            0, 100, 300, 600, 1000, 2000, 3500, 5500, 8000, 11000
    };

    public static final int MAX_LEVEL = LEVEL_THRESHOLDS.length;

    /**
     * The level a user with the given cumulative growth value holds.
     */
    public int levelFor(int growthValue) {
        int level = 1;
        for (int i = LEVEL_THRESHOLDS.length - 1; i >= 0; i--) {
            if (growthValue >= LEVEL_THRESHOLDS[i]) {
                level = i + 1;
                break;
            }
        }
        return level;
    }

    /**
     * Growth still required to reach the next level, 0 at max level.
     */
    public int growthToNextLevel(int growthValue) {
        int level = levelFor(growthValue);
        if (level >= MAX_LEVEL) {
            return 0;
        }
        return LEVEL_THRESHOLDS[level] - growthValue;
    }

    /**
     * Cumulative growth threshold of the given level (1-based).
     */
    public int thresholdOf(int level) {
        int bounded = Math.min(Math.max(level, 1), MAX_LEVEL);
        return LEVEL_THRESHOLDS[bounded - 1];
    }
}
