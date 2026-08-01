package com.novaplay.module.user.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.application.query.BlacklistQuery;
import com.novaplay.module.user.application.support.UserBriefResolver;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.application.vo.UserBriefVO;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * Blacklist use cases (黑名单): block, unblock, list and the blocked
 * check. Blocking also severs any follow relation in both directions.
 */
@Service
@RequiredArgsConstructor
public class BlacklistApplicationService {

    private final BlacklistGateway blacklistGateway;
    private final FollowRelationGateway followRelationGateway;
    private final UserFinder userFinder;
    private final UserBriefResolver userBriefResolver;
    private final Clock clock;

    /**
     * 加入黑名单；同时解除双向关注关系.
     */
    public void block(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException(UserErrorCode.CANNOT_BLOCK_SELF);
        }
        User user = userFinder.loadUser(userId);
        user.assertActive();
        userFinder.loadUser(targetUserId);
        blacklistGateway.block(userId, targetUserId, clock.millis());
        followRelationGateway.unfollow(userId, targetUserId);
        followRelationGateway.unfollow(targetUserId, userId);
    }

    /**
     * 移除黑名单.
     */
    public void unblock(Long userId, Long targetUserId) {
        blacklistGateway.unblock(userId, targetUserId);
    }

    /**
     * 黑名单列表.
     */
    public PageResult<UserBriefVO> list(Long userId, BlacklistQuery query) {
        long total = blacklistGateway.count(userId);
        List<Long> ids = blacklistGateway.page(userId, query.getOffset(), query.getPageSize());
        List<UserBriefVO> list = ids.stream()
                .map(id -> userBriefResolver.resolve(id, null))
                .toList();
        return PageResult.of(list, total, query.getPageNum(), query.getPageSize());
    }

    /**
     * 是否拉黑判断.
     */
    public boolean isBlocked(Long userId, Long targetUserId) {
        return blacklistGateway.isBlocked(userId, targetUserId);
    }
}
