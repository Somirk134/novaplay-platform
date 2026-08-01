package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.query.BlacklistQuery;
import com.novaplay.module.user.application.service.BlacklistApplicationService;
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
 * Blacklist endpoints (拉黑/取消拉黑/黑名单列表/是否拉黑判断).
 */
@RestController
@RequestMapping("/api/v1/users/me/blacklist")
@RequiredArgsConstructor
public class BlacklistController {

    private final BlacklistApplicationService blacklistApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping("/{targetUserId}")
    public Result<Void> block(@PathVariable Long targetUserId) {
        blacklistApplicationService.block(currentUserResolver.requireUserId(), targetUserId);
        return Result.success();
    }

    @DeleteMapping("/{targetUserId}")
    public Result<Void> unblock(@PathVariable Long targetUserId) {
        blacklistApplicationService.unblock(currentUserResolver.requireUserId(), targetUserId);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<UserBriefVO>> list(BlacklistQuery query) {
        return Result.success(
                blacklistApplicationService.list(currentUserResolver.requireUserId(), query));
    }

    @GetMapping("/{targetUserId}/exists")
    public Result<Boolean> isBlocked(@PathVariable Long targetUserId) {
        return Result.success(blacklistApplicationService.isBlocked(
                currentUserResolver.requireUserId(), targetUserId));
    }
}
