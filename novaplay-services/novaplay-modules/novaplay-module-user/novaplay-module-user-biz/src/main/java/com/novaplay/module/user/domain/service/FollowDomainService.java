package com.novaplay.module.user.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.PrivacySettings;

/**
 * Follow rules spanning two users and the blacklist - logic that belongs
 * to no single aggregate (关注系统).
 */
public class FollowDomainService {

    private final FollowRelationGateway followRelationGateway;
    private final BlacklistGateway blacklistGateway;

    public FollowDomainService(FollowRelationGateway followRelationGateway,
                               BlacklistGateway blacklistGateway) {
        this.followRelationGateway = followRelationGateway;
        this.blacklistGateway = blacklistGateway;
    }

    /**
     * Full guard chain before a follow is written: self-follow, target
     * liveness, target privacy, blacklist and duplication.
     */
    public void assertCanFollow(User follower, User target, PrivacySettings targetPrivacy) {
        if (follower.getId().equals(target.getId())) {
            throw new BusinessException(UserErrorCode.CANNOT_FOLLOW_SELF);
        }
        target.assertActive();
        if (!targetPrivacy.allowFollow()) {
            throw new BusinessException(UserErrorCode.FOLLOW_BLOCKED);
        }
        if (blacklistGateway.isBlocked(target.getId(), follower.getId())) {
            throw new BusinessException(UserErrorCode.BLOCKED_BY_TARGET);
        }
        if (followRelationGateway.isFollowing(follower.getId(), target.getId())) {
            throw new BusinessException(UserErrorCode.ALREADY_FOLLOWED);
        }
    }

    /**
     * 互关: both directions present.
     */
    public boolean isMutual(Long userId, Long targetUserId) {
        return followRelationGateway.isFollowing(userId, targetUserId)
                && followRelationGateway.isFollowing(targetUserId, userId);
    }
}
