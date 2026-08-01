package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.CursorPageDTO;
import com.novaplay.module.social.api.dto.GetFeedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/feed")
public class FeedController {
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<CursorPageDTO> feed(GetFeedQuery query) {
        return Result.success(socialQueryApi.getFeed(query));
    }
}
