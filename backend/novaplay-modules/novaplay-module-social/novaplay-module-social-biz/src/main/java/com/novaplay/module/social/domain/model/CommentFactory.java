package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.ContentBody;

public final class CommentFactory {
    private CommentFactory() {}

    public static Comment create(Long postId, Long userId, String content, Long parentId, Long rootId, Long replyToUserId) {
        Long resolvedRoot = parentId == null ? null : (rootId == null ? parentId : rootId);
        return Comment.create(postId, userId, ContentBody.of(content), parentId, resolvedRoot, replyToUserId);
    }
}
