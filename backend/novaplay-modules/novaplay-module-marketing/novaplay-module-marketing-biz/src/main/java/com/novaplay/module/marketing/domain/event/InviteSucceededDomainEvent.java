package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class InviteSucceededDomainEvent extends AbstractDomainEvent {
    private final Long inviteRecordId;
    private final Long inviterId;
    private final Long inviteeId;

    public InviteSucceededDomainEvent(Long inviteRecordId, Long inviterId, Long inviteeId) {
        this.inviteRecordId = inviteRecordId;
        this.inviterId = inviterId;
        this.inviteeId = inviteeId;
    }

    @Override public String getAggregateId() { return String.valueOf(inviteRecordId); }
    @Override public String getAggregateType() { return "InviteRecord"; }
}
