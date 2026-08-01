package com.novaplay.module.marketing.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import lombok.Getter;

@Getter
public class MembershipChangedDomainEvent extends AbstractDomainEvent {
    private final Long membershipId;
    private final Long userId;
    private final String levelCode;
    private final MembershipStatus status;

    public MembershipChangedDomainEvent(Long membershipId, Long userId, String levelCode,
                                        MembershipStatus status) {
        this.membershipId = membershipId;
        this.userId = userId;
        this.levelCode = levelCode;
        this.status = status;
    }

    @Override public String getAggregateId() { return String.valueOf(membershipId); }
    @Override public String getAggregateType() { return "Membership"; }
}
