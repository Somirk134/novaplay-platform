package com.novaplay.module.user.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

/**
 * User domain cache keys and TTLs. Shared by the application layer and
 * the Redis-backed gateway implementations in infrastructure.
 */
public final class UserCacheKeys {

    private UserCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "user:";

    /** 用户资料缓存（String, JSON of UserProfileDTO） */
    public static final String PROFILE = PREFIX + "profile:";
    public static final Duration PROFILE_TTL = Duration.ofMinutes(30);

    /** 主页缓存（String, JSON of UserHomepageVO） */
    public static final String HOMEPAGE = PREFIX + "homepage:";
    public static final Duration HOMEPAGE_TTL = Duration.ofMinutes(10);

    /** 关注缓存（ZSet: member=targetUserId, score=followedAtMillis） */
    public static final String FOLLOWING = PREFIX + "follow:following:";
    /** 粉丝缓存（ZSet: member=followerUserId, score=followedAtMillis） */
    public static final String FOLLOWERS = PREFIX + "follow:followers:";

    /** 黑名单（ZSet: member=blockedUserId, score=blockedAtMillis） */
    public static final String BLACKLIST = PREFIX + "blacklist:";

    /** 最近浏览（ZSet: member=companionId, score=browsedAtMillis） */
    public static final String BROWSE_HISTORY = PREFIX + "browse:";
    public static final int BROWSE_CAPACITY = 100;
    public static final Duration BROWSE_TTL = Duration.ofDays(30);

    /** 在线状态（String with TTL, value=lastOnlineAt ISO） */
    public static final String PRESENCE = PREFIX + "presence:";
    public static final Duration PRESENCE_TTL = Duration.ofMinutes(5);

    /** 最后在线时间（String, value=ISO, 无 TTL） */
    public static final String LAST_ONLINE = PREFIX + "presence:last:";

    /** 信用冻结标记（String, value=reason） */
    public static final String CREDIT_FREEZE = PREFIX + "credit:freeze:";

    /** 热门用户缓存（预留） */
    public static final String HOT_USERS = PREFIX + "hot";

    public static String profile(Long userId) {
        return PROFILE + userId;
    }

    public static String homepage(Long userId) {
        return HOMEPAGE + userId;
    }

    public static String following(Long userId) {
        return FOLLOWING + userId;
    }

    public static String followers(Long userId) {
        return FOLLOWERS + userId;
    }

    public static String blacklist(Long userId) {
        return BLACKLIST + userId;
    }

    public static String browseHistory(Long userId) {
        return BROWSE_HISTORY + userId;
    }

    public static String presence(Long userId) {
        return PRESENCE + userId;
    }

    public static String lastOnline(Long userId) {
        return LAST_ONLINE + userId;
    }

    public static String creditFreeze(Long userId) {
        return CREDIT_FREEZE + userId;
    }
}
