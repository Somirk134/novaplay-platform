package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.query.BrowseHistoryQuery;
import com.novaplay.module.user.application.service.BrowseHistoryApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Browse history endpoints (最近浏览/历史记录/清空); capacity trimming and
 * TTL-based auto-cleanup happen inside the Redis gateway.
 */
@RestController
@RequestMapping("/api/v1/users/me/browse-history")
@RequiredArgsConstructor
public class BrowseHistoryController {

    private final BrowseHistoryApplicationService browseHistoryApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping("/{companionId}")
    public Result<Void> record(@PathVariable Long companionId) {
        browseHistoryApplicationService.record(currentUserResolver.requireUserId(), companionId);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<Long>> recent(BrowseHistoryQuery query) {
        return Result.success(browseHistoryApplicationService.recent(
                currentUserResolver.requireUserId(), query));
    }

    @DeleteMapping
    public Result<Void> clear() {
        browseHistoryApplicationService.clear(currentUserResolver.requireUserId());
        return Result.success();
    }
}
