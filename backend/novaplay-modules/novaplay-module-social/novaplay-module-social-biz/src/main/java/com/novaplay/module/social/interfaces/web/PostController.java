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
@RequestMapping("/api/v1/post")
public class PostController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<PageResult<PostSummaryDTO>> list(ListPostsQuery query) {
        return Result.success(socialQueryApi.listPosts(query));
    }

    @PostMapping
    public Result<Long> create(@RequestBody CreatePostCommand command) {
        return Result.success(socialApi.createPost(command));
    }

    @GetMapping("/{id}")
    public Result<PostDTO> detail(@PathVariable Long id, @RequestParam(required = false) Long viewerId) {
        GetPostQuery q = new GetPostQuery(); q.setPostId(id); q.setViewerId(viewerId);
        return Result.success(socialQueryApi.getPost(q));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UpdatePostCommand command) {
        command.setPostId(id); socialApi.updatePost(command); return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestParam Long operatorId,
                               @RequestParam(required = false) String reason) {
        DeletePostCommand cmd = new DeletePostCommand();
        cmd.setPostId(id); cmd.setOperatorId(operatorId); cmd.setReason(reason);
        socialApi.deletePost(cmd); return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, @RequestParam Long userId) {
        LikeCommand cmd = new LikeCommand(); cmd.setUserId(userId); cmd.setTargetType("POST"); cmd.setTargetId(id);
        socialApi.like(cmd); return Result.success();
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(@PathVariable Long id, @RequestParam Long userId) {
        UnlikeCommand cmd = new UnlikeCommand(); cmd.setUserId(userId); cmd.setTargetType("POST"); cmd.setTargetId(id);
        socialApi.unlike(cmd); return Result.success();
    }

    @PostMapping("/{id}/report")
    public Result<Long> report(@PathVariable Long id, @RequestBody ReportPostCommand command) {
        command.setPostId(id); return Result.success(socialApi.reportPost(command));
    }
}
