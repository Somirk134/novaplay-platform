package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class PostPublishedDomainEvent extends AbstractDomainEvent {
    private final Long postId;
    private final Long authorId;

    public PostPublishedDomainEvent(Long postId, Long authorId) {
        this.postId = postId;
        this.authorId = authorId;
    }

    @Override public String getAggregateId() { return String.valueOf(postId); }
    @Override public String getAggregateType() { return "Post"; }
}
