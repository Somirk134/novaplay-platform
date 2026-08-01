package com.novaplay.module.social.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.SocialStatisticsApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialAdminController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;
    private final SocialStatisticsApi socialStatisticsApi;

    @GetMapping("/api/v1/admin/post")
    public Result<PageResult<PostSummaryDTO>> posts(ListPostsQuery query) {
        return Result.success(socialQueryApi.listPosts(query));
    }

    @PostMapping("/api/v1/admin/post/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestParam(required = false) Long operatorId) {
        PublishPostCommand cmd = new PublishPostCommand(); cmd.setPostId(id); cmd.setOperatorId(operatorId);
        socialApi.publishPost(cmd); return Result.success();
    }

    @PostMapping("/api/v1/admin/post/{id}/hide")
    public Result<Void> hide(@PathVariable Long id, @RequestParam(required = false) Long operatorId,
                             @RequestParam(required = false) String reason) {
        HidePostCommand cmd = new HidePostCommand(); cmd.setPostId(id); cmd.setOperatorId(operatorId); cmd.setReason(reason);
        socialApi.hidePost(cmd); return Result.success();
    }

    @DeleteMapping("/api/v1/admin/post/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestParam(required = false) Long operatorId) {
        DeletePostCommand cmd = new DeletePostCommand(); cmd.setPostId(id); cmd.setOperatorId(operatorId);
        socialApi.deletePost(cmd); return Result.success();
    }

    @GetMapping("/api/v1/admin/topic")
    public Result<PageResult<TopicDTO>> topics(ListTopicsQuery query) {
        return Result.success(socialQueryApi.listTopics(query));
    }

    @PostMapping("/api/v1/admin/topic")
    public Result<Long> createTopic(@RequestBody CreateTopicCommand command) {
        return Result.success(socialApi.createTopic(command));
    }

    @PutMapping("/api/v1/admin/topic/{id}")
    public Result<Void> updateTopic(@PathVariable Long id, @RequestBody UpdateTopicCommand command) {
        command.setTopicId(id); socialApi.updateTopic(command); return Result.success();
    }

    @PostMapping("/api/v1/admin/topic/{id}/online")
    public Result<Void> online(@PathVariable Long id) {
        OnlineTopicCommand cmd = new OnlineTopicCommand(); cmd.setTopicId(id);
        socialApi.onlineTopic(cmd); return Result.success();
    }

    @PostMapping("/api/v1/admin/topic/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        OfflineTopicCommand cmd = new OfflineTopicCommand(); cmd.setTopicId(id);
        socialApi.offlineTopic(cmd); return Result.success();
    }

    @PostMapping("/api/v1/admin/topic/{id}/hot")
    public Result<Void> hot(@PathVariable Long id, @RequestBody MarkTopicHotCommand command) {
        command.setTopicId(id); socialApi.markTopicHot(command); return Result.success();
    }

    @GetMapping("/api/v1/admin/statistics")
    public Result<SocialAdminStatisticsDTO> statistics() {
        return Result.success(socialStatisticsApi.getAdminStatistics());
    }
}
