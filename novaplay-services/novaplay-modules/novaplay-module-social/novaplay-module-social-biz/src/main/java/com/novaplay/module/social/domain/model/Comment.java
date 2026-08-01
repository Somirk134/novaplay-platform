package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.CommentStatus;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Comment {
    private Long id;
    private Long postId;
    private Long userId;
    private ContentBody content;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
    private CommentStatus status;
    private long likeCount;
    private long replyCount;
    private String ipRegion;
    private boolean deleted;

    public static Comment create(Long postId, Long userId, ContentBody content,
                                 Long parentId, Long rootId, Long replyToUserId) {
        return Comment.builder()
                .postId(postId).userId(userId).content(content)
                .parentId(parentId).rootId(rootId).replyToUserId(replyToUserId)
                .status(CommentStatus.NORMAL).likeCount(0).replyCount(0).deleted(false)
                .build();
    }

    public Reply asReply() {
        if (parentId == null) return null;
        return Reply.builder().commentId(id).parentId(parentId).rootId(rootId).replyToUserId(replyToUserId).build();
    }

    public void delete() {
        if (status == CommentStatus.DELETED) {
            throw new BusinessException(SocialErrorCode.INVALID_COMMENT_STATUS);
        }
        status = CommentStatus.DELETED;
        deleted = true;
    }

    public void hide() { status = CommentStatus.HIDDEN; }
    public void increaseLike() { likeCount++; }
    public void decreaseLike() { if (likeCount > 0) likeCount--; }
    public void increaseReply() { replyCount++; }
    public void decreaseReply() { if (replyCount > 0) replyCount--; }
}
