package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CommentCreatedDomainEvent extends AbstractDomainEvent {
    private final Long commentId;
    private final Long postId;
    private final Long userId;

    public CommentCreatedDomainEvent(Long commentId, Long postId, Long userId) {
        this.commentId = commentId;
        this.postId = postId;
        this.userId = userId;
    }

    @Override public String getAggregateId() { return String.valueOf(commentId); }
    @Override public String getAggregateType() { return "Comment"; }
}
