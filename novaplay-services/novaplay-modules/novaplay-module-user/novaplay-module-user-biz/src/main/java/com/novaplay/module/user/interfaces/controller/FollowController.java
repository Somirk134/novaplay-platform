package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.query.FollowListQuery;
import com.novaplay.module.user.application.service.FollowApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.application.vo.UserBriefVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Follow system endpoints (关注/取消关注/关注列表/粉丝列表/互关判断).
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class FollowController {

    private final FollowApplicationService followApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping("/{targetUserId}/follow")
    public Result<Void> follow(@PathVariable Long targetUserId) {
        followApplicationService.follow(currentUserResolver.requireUserId(), targetUserId);
        return Result.success();
    }

    @DeleteMapping("/{targetUserId}/follow")
    public Result<Void> unfollow(@PathVariable Long targetUserId) {
        followApplicationService.unfollow(currentUserResolver.requireUserId(), targetUserId);
        return Result.success();
    }

    /**
     * Following list; {@code query.userId} defaults to the current user.
     */
    @GetMapping("/me/following")
    public Result<PageResult<UserBriefVO>> followingList(FollowListQuery query) {
        return Result.success(followApplicationService.followingList(
                currentUserResolver.requireUserId(), query));
    }

    /**
     * Follower list; {@code query.userId} defaults to the current user.
     */
    @GetMapping("/me/followers")
    public Result<PageResult<UserBriefVO>> followerList(FollowListQuery query) {
        return Result.success(followApplicationService.followerList(
                currentUserResolver.requireUserId(), query));
    }

    @GetMapping("/{targetUserId}/follow/mutual")
    public Result<Boolean> isMutual(@PathVariable Long targetUserId) {
        return Result.success(followApplicationService.isMutual(
                currentUserResolver.requireUserId(), targetUserId));
    }
}
