package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.dto.FavoriteDTO;
import com.novaplay.module.user.application.query.FavoriteListQuery;
import com.novaplay.module.user.application.service.FavoriteApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Companion favorite endpoints (收藏/取消收藏/收藏列表/收藏统计).
 */
@RestController
@RequestMapping("/api/v1/users/me/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteApplicationService favoriteApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping("/{companionId}")
    public Result<Void> favorite(@PathVariable Long companionId) {
        favoriteApplicationService.favorite(currentUserResolver.requireUserId(), companionId);
        return Result.success();
    }

    @DeleteMapping("/{companionId}")
    public Result<Void> unfavorite(@PathVariable Long companionId) {
        favoriteApplicationService.unfavorite(currentUserResolver.requireUserId(), companionId);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<FavoriteDTO>> list(FavoriteListQuery query) {
        return Result.success(
                favoriteApplicationService.list(currentUserResolver.requireUserId(), query));
    }

    @GetMapping("/count")
    public Result<Long> count() {
        return Result.success(
                favoriteApplicationService.count(currentUserResolver.requireUserId()));
    }
}
