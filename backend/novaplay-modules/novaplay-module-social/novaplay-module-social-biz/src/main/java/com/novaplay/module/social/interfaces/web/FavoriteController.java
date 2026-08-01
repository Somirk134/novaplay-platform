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
@RequestMapping("/api/v1/favorite")
public class FavoriteController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<PageResult<PostSummaryDTO>> list(ListFavoritesQuery query) {
        return Result.success(socialQueryApi.listFavorites(query));
    }

    @PostMapping
    public Result<Void> favorite(@RequestBody FavoritePostCommand command) {
        socialApi.favorite(command); return Result.success();
    }

    @DeleteMapping
    public Result<Void> cancel(@RequestParam Long userId, @RequestParam Long postId) {
        UnfavoritePostCommand cmd = new UnfavoritePostCommand();
        cmd.setUserId(userId); cmd.setPostId(postId);
        socialApi.cancelFavorite(cmd); return Result.success();
    }
}
