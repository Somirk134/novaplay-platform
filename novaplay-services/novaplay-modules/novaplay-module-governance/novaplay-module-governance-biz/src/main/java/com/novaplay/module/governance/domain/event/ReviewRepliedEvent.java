package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewRepliedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final Long replyId;
    private final String replyType;
    private final Long replierId;
    public ReviewRepliedEvent(Long reviewId, Long replyId, String replyType, Long replierId) {
        this.reviewId = reviewId;
        this.replyId = replyId;
        this.replyType = replyType;
        this.replierId = replierId;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
