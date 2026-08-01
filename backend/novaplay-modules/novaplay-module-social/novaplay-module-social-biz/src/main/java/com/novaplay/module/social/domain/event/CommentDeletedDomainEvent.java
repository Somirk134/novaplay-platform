package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CommentDeletedDomainEvent extends AbstractDomainEvent {
    private final Long commentId;
    private final Long postId;

    public CommentDeletedDomainEvent(Long commentId, Long postId) {
        this.commentId = commentId;
        this.postId = postId;
    }

    @Override public String getAggregateId() { return String.valueOf(commentId); }
    @Override public String getAggregateType() { return "Comment"; }
}
