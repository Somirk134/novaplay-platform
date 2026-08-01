package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class FollowChangedDomainEvent extends AbstractDomainEvent {
    private final Long followerId;
    private final String followType;
    private final Long followTargetId;
    private final boolean followed;
    private final boolean mutual;

    public FollowChangedDomainEvent(Long followerId, String followType, Long followTargetId, boolean followed, boolean mutual) {
        this.followerId = followerId;
        this.followType = followType;
        this.followTargetId = followTargetId;
        this.followed = followed;
        this.mutual = mutual;
    }

    @Override public String getAggregateId() { return String.valueOf(followerId); }
    @Override public String getAggregateType() { return "Follow"; }
}
