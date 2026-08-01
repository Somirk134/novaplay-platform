package com.novaplay.module.user.api.event;

/**
 * User domain event routing keys on the unified domain events exchange.
 */
public final class UserEventTopics {

    private UserEventTopics() {
    }

    public static final String USER_REGISTERED = "user.registered";
    public static final String REAL_NAME_APPLIED = "user.realname.applied";
    public static final String REAL_NAME_APPROVED = "user.realname.approved";
    public static final String REAL_NAME_REJECTED = "user.realname.rejected";
    public static final String CREDIT_CHANGED = "user.credit.changed";
    public static final String LEVEL_UPGRADED = "user.level.upgraded";
    public static final String USER_FOLLOWED = "user.follow.created";
    public static final String USER_UNFOLLOWED = "user.follow.removed";
    public static final String USER_DEACTIVATED = "user.deactivated";
}
