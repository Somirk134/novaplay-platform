package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/follow")
public class FollowController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<?> list(@RequestParam(required = false) String mode,
                          ListFollowersQuery followersQuery, ListFollowingQuery followingQuery) {
        if ("following".equalsIgnoreCase(mode)) {
            return Result.success(socialQueryApi.listFollowing(followingQuery));
        }
        return Result.success(socialQueryApi.listFollowers(followersQuery));
    }

    @PostMapping
    public Result<Void> follow(@RequestBody FollowCommand command) {
        socialApi.follow(command); return Result.success();
    }

    @DeleteMapping
    public Result<Void> unfollow(@RequestBody UnfollowCommand command) {
        socialApi.unfollow(command); return Result.success();
    }
}
