package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/topic")
public class TopicController {
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<?> list(@RequestParam(required = false) Boolean hot, ListHotTopicsQuery hotQuery, ListTopicsQuery listQuery) {
        if (Boolean.TRUE.equals(hot)) {
            return Result.success(socialQueryApi.listHotTopics(hotQuery));
        }
        return Result.success(socialQueryApi.listTopics(listQuery));
    }

    @GetMapping("/{idOrCode}")
    public Result<TopicDTO> detail(@PathVariable String idOrCode) {
        GetTopicQuery q = new GetTopicQuery();
        try { q.setTopicId(Long.parseLong(idOrCode)); }
        catch (NumberFormatException ex) { q.setTopicCode(idOrCode); }
        return Result.success(socialQueryApi.getTopic(q));
    }
}
