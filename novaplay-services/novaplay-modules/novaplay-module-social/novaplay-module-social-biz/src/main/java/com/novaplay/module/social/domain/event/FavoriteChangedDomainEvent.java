package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class FavoriteChangedDomainEvent extends AbstractDomainEvent {
    private final Long userId;
    private final Long postId;
    private final boolean favorited;

    public FavoriteChangedDomainEvent(Long userId, Long postId, boolean favorited) {
        this.userId = userId;
        this.postId = postId;
        this.favorited = favorited;
    }

    @Override public String getAggregateId() { return String.valueOf(userId); }
    @Override public String getAggregateType() { return "Favorite"; }
}
