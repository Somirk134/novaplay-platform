package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.service.UserHomepageQueryService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.application.vo.UserHomepageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public homepage endpoint (个人主页); anonymous visitors may view public
 * homepages, privacy / blacklist rules are enforced by the query service.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserHomepageController {

    private final UserHomepageQueryService homepageQueryService;
    private final CurrentUserResolver currentUserResolver;

    @GetMapping("/{userId}/homepage")
    public Result<UserHomepageVO> homepage(@PathVariable Long userId) {
        return Result.success(homepageQueryService.homepage(
                userId, currentUserResolver.currentUserIdOrNull()));
    }
}
