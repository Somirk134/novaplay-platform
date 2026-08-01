package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.application.query.FollowListQuery;
import com.novaplay.module.user.application.support.UserBriefResolver;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.application.vo.UserBriefVO;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.event.UserFollowedEvent;
import com.novaplay.module.user.domain.event.UserUnfollowedEvent;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.service.FollowDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * Follow system use cases (关注系统): follow, unfollow, following/fan
 * lists and the mutual check. The relation store is the Redis gateway.
 */
@Service
@RequiredArgsConstructor
public class FollowApplicationService {

    private final FollowRelationGateway followRelationGateway;
    private final FollowDomainService followDomainService;
    private final UserFinder userFinder;
    private final UserBriefResolver userBriefResolver;
    private final CacheService cacheService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    /**
     * 关注.
     */
    public void follow(Long userId, Long targetUserId) {
        User follower = userFinder.loadUser(userId);
        follower.assertActive();
        User target = userFinder.loadUser(targetUserId);
        UserPreference targetPreference = userFinder.loadOrInitPreference(targetUserId);
        followDomainService.assertCanFollow(follower, target, targetPreference.getPrivacy());

        followRelationGateway.follow(userId, targetUserId, clock.millis());
        boolean mutual = followRelationGateway.isFollowing(targetUserId, userId);
        eventPublisher.publish(new UserFollowedEvent(userId, targetUserId, mutual));
        evictHomepages(userId, targetUserId);
    }

    /**
     * 取消关注.
     */
    public void unfollow(Long userId, Long targetUserId) {
        if (!followRelationGateway.isFollowing(userId, targetUserId)) {
            throw new BusinessException(UserErrorCode.NOT_FOLLOWED);
        }
        followRelationGateway.unfollow(userId, targetUserId);
        eventPublisher.publish(new UserUnfollowedEvent(userId, targetUserId));
        evictHomepages(userId, targetUserId);
    }

    /**
     * 关注列表：users the subject follows, newest first.
     */
    public PageResult<UserBriefVO> followingList(Long currentUserId, FollowListQuery query) {
        Long subjectId = query.getUserId() != null ? query.getUserId() : currentUserId;
        long total = followRelationGateway.followingCount(subjectId);
        List<Long> ids = followRelationGateway.followingPage(
                subjectId, query.getOffset(), query.getPageSize());
        List<UserBriefVO> list = ids.stream()
                .map(targetId -> userBriefResolver.resolve(targetId,
                        followRelationGateway.isFollowing(targetId, subjectId)))
                .toList();
        return PageResult.of(list, total, query.getPageNum(), query.getPageSize());
    }

    /**
     * 粉丝列表：users following the subject, newest first.
     */
    public PageResult<UserBriefVO> followerList(Long currentUserId, FollowListQuery query) {
        Long subjectId = query.getUserId() != null ? query.getUserId() : currentUserId;
        long total = followRelationGateway.followerCount(subjectId);
        List<Long> ids = followRelationGateway.followerPage(
                subjectId, query.getOffset(), query.getPageSize());
        List<UserBriefVO> list = ids.stream()
                .map(followerId -> userBriefResolver.resolve(followerId,
                        followRelationGateway.isFollowing(subjectId, followerId)))
                .toList();
        return PageResult.of(list, total, query.getPageNum(), query.getPageSize());
    }

    /**
     * 互关判断.
     */
    public boolean isMutual(Long userId, Long targetUserId) {
        return followDomainService.isMutual(userId, targetUserId);
    }

    private void evictHomepages(Long userId, Long targetUserId) {
        cacheService.delete(UserCacheKeys.homepage(userId));
        cacheService.delete(UserCacheKeys.homepage(targetUserId));
    }
}
