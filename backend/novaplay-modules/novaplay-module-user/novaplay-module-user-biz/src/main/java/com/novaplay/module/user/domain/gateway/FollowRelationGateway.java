package com.novaplay.module.user.domain.gateway;

import java.util.List;

/**
 * Follow relation store port (关注/粉丝).
 *
 * <p>Persistent follow storage (social_follow) belongs to the social
 * domain and is scheduled for V2.0; until then Redis is the
 * authoritative interim store - see the Design Gap Report.
 */
public interface FollowRelationGateway {

    void follow(Long userId, Long targetUserId, long timestampMillis);

    void unfollow(Long userId, Long targetUserId);

    boolean isFollowing(Long userId, Long targetUserId);

    long followingCount(Long userId);

    long followerCount(Long userId);

    /**
     * Page of user IDs the user follows, newest first.
     */
    List<Long> followingPage(Long userId, int offset, int limit);

    /**
     * Page of follower user IDs, newest first.
     */
    List<Long> followerPage(Long userId, int offset, int limit);
}
