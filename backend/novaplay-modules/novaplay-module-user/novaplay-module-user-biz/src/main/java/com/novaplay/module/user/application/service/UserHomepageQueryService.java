package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.application.vo.UserHomepageVO;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.gateway.HomepageStatsGateway;
import com.novaplay.module.user.domain.gateway.PresenceGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.vo.PrivacySettings;
import com.novaplay.module.user.domain.model.vo.UserExternalStats;
import com.novaplay.module.user.domain.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Homepage query use case (个人主页): assembles the public view from
 * the user aggregate, profile, cross-domain statistics and social
 * counters. The viewer-independent part is cached; viewer-relative
 * fields (followedByMe/mutual) are filled per request.
 */
@Service
@RequiredArgsConstructor
public class UserHomepageQueryService {

    private final UserFinder userFinder;
    private final HomepageStatsGateway homepageStatsGateway;
    private final FollowRelationGateway followRelationGateway;
    private final FavoriteRepository favoriteRepository;
    private final PresenceGateway presenceGateway;
    private final BlacklistGateway blacklistGateway;
    private final CacheService cacheService;

    /**
     * 主页信息；{@code viewerId} 为 {@code null} 时按匿名访客处理.
     */
    public UserHomepageVO homepage(Long targetUserId, Long viewerId) {
        boolean self = targetUserId.equals(viewerId);
        PrivacySettings privacy = userFinder.loadOrInitPreference(targetUserId).getPrivacy();
        if (!self && !privacy.homepagePublic()) {
            throw new BusinessException(UserErrorCode.HOMEPAGE_PRIVATE);
        }
        if (!self && viewerId != null && blacklistGateway.isBlocked(targetUserId, viewerId)) {
            throw new BusinessException(UserErrorCode.HOMEPAGE_PRIVATE);
        }

        UserHomepageVO vo = loadBase(targetUserId);
        fillOnlineStatus(vo, targetUserId, self, privacy);
        fillViewerView(vo, targetUserId, viewerId, self);
        return vo;
    }

    /**
     * Viewer-independent part, cache-aside under {@code HOMEPAGE}.
     */
    private UserHomepageVO loadBase(Long targetUserId) {
        String cacheKey = UserCacheKeys.homepage(targetUserId);
        return cacheService.get(cacheKey, UserHomepageVO.class)
                .orElseGet(() -> {
                    UserHomepageVO vo = buildBase(targetUserId);
                    cacheService.set(cacheKey, vo, UserCacheKeys.HOMEPAGE_TTL);
                    return vo;
                });
    }

    private UserHomepageVO buildBase(Long targetUserId) {
        User user = userFinder.loadUser(targetUserId);
        UserProfile profile = userFinder.loadProfile(targetUserId);
        UserExternalStats stats = homepageStatsGateway.statsOf(targetUserId);
        return UserHomepageVO.builder()
                .userId(user.getId())
                .userNo(user.getUserNo())
                .nickname(user.getNickname().value())
                .avatarUrl(profile.getAvatarUrl())
                .signature(profile.getSignature())
                .gender(profile.getGender().getCode())
                .province(profile.getRegion().province())
                .city(profile.getRegion().city())
                .userLevel(user.getUserLevel())
                .realNamed(user.isRealNamed())
                .companion(user.isCompanion())
                .orderCount(stats.orderCount())
                .completedOrderCount(stats.completedOrderCount())
                .reviewCount(stats.reviewCount())
                .rating(stats.rating())
                .likeCount(stats.likeCount())
                .followingCount(followRelationGateway.followingCount(targetUserId))
                .followerCount(followRelationGateway.followerCount(targetUserId))
                .favoriteCount(favoriteRepository.countByUserId(targetUserId))
                .createdAt(user.getCreatedAt())
                .build();
    }

    /**
     * 在线状态：自己总是可见，他人受 showOnlineStatus 隐私开关控制.
     */
    private void fillOnlineStatus(UserHomepageVO vo, Long targetUserId,
                                  boolean self, PrivacySettings privacy) {
        if (self || privacy.showOnlineStatus()) {
            vo.setOnline(presenceGateway.isOnline(targetUserId));
            presenceGateway.lastOnlineAt(targetUserId).ifPresent(vo::setLastOnlineAt);
        } else {
            vo.setOnline(null);
            vo.setLastOnlineAt(null);
        }
    }

    /**
     * 观察者视角字段；匿名或本人访问时保持 {@code null}.
     */
    private void fillViewerView(UserHomepageVO vo, Long targetUserId,
                                Long viewerId, boolean self) {
        if (self || viewerId == null) {
            vo.setFollowedByMe(null);
            vo.setMutual(null);
            return;
        }
        boolean followedByMe = followRelationGateway.isFollowing(viewerId, targetUserId);
        vo.setFollowedByMe(followedByMe);
        vo.setMutual(followedByMe && followRelationGateway.isFollowing(targetUserId, viewerId));
    }
}
