package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class CommentDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long commentId;
    private Long postId;
    private Long userId;
    private String content;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
    private Long replyCount;
    private Long likeCount;
    private String status;
    private java.time.LocalDateTime createdAt;
}
