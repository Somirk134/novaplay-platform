package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewLikedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final Long userId;
    private final boolean liked;
    private final int likeCount;
    public ReviewLikedEvent(Long reviewId, Long userId, boolean liked, int likeCount) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.liked = liked;
        this.likeCount = likeCount;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
