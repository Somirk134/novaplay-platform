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
@RequestMapping("/api/v1/comment")
public class CommentController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<PageResult<CommentDTO>> list(ListCommentsQuery query) {
        return Result.success(socialQueryApi.listComments(query));
    }

    @PostMapping
    public Result<Long> create(@RequestBody CreateCommentCommand command) {
        return Result.success(socialApi.createComment(command));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestParam Long operatorId) {
        DeleteCommentCommand cmd = new DeleteCommentCommand();
        cmd.setCommentId(id); cmd.setOperatorId(operatorId);
        socialApi.deleteComment(cmd); return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, @RequestParam Long userId) {
        LikeCommand cmd = new LikeCommand(); cmd.setUserId(userId); cmd.setTargetType("COMMENT"); cmd.setTargetId(id);
        socialApi.like(cmd); return Result.success();
    }

    @PostMapping("/{id}/report")
    public Result<Long> report(@PathVariable Long id, @RequestBody ReportCommentCommand command) {
        command.setCommentId(id); return Result.success(socialApi.reportComment(command));
    }
}
