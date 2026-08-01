package com.novaplay.module.social.domain.model;

import lombok.Builder;
import lombok.Getter;

/** Reply is modeled as Comment with parentId; this entity captures reply metadata. */
@Getter
@Builder
public class Reply {
    private Long commentId;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
}
