package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class PostUpdatedDomainEvent extends AbstractDomainEvent {
    private final Long postId;

    public PostUpdatedDomainEvent(Long postId) {
        this.postId = postId;
    }

    @Override public String getAggregateId() { return String.valueOf(postId); }
    @Override public String getAggregateType() { return "Post"; }
}
