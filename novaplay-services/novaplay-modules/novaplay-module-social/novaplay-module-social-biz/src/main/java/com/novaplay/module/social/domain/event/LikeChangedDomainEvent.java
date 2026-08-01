package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class LikeChangedDomainEvent extends AbstractDomainEvent {
    private final String targetType;
    private final Long targetId;
    private final Long userId;
    private final boolean liked;
    private final long likeCount;

    public LikeChangedDomainEvent(String targetType, Long targetId, Long userId, boolean liked, long likeCount) {
        this.targetType = targetType;
        this.targetId = targetId;
        this.userId = userId;
        this.liked = liked;
        this.likeCount = likeCount;
    }

    @Override public String getAggregateId() { return String.valueOf(targetType); }
    @Override public String getAggregateType() { return "Like"; }
}
