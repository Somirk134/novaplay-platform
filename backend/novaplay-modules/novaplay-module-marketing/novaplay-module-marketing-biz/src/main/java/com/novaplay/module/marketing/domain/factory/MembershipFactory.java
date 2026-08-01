package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import com.novaplay.module.marketing.domain.model.Membership;

import java.time.LocalDateTime;

public final class MembershipFactory {

    private MembershipFactory() {
    }

    public static Membership createPending(Long userId, String levelCode, LocalDateTime startAt,
                                           LocalDateTime endAt, String sourceOrderNo) {
        return Membership.createPending(userId, levelCode, startAt, endAt, sourceOrderNo);
    }

    public static Membership grantActive(Long userId, String levelCode, LocalDateTime startAt,
                                         LocalDateTime endAt, String privilegesSnapshot, String sourceOrderNo,
                                         LocalDateTime now) {
        Membership membership = Membership.builder()
                .userId(userId)
                .levelCode(levelCode)
                .status(MembershipStatus.PENDING)
                .startAt(startAt)
                .endAt(endAt)
                .autoRenew(false)
                .privilegesSnapshot(privilegesSnapshot)
                .sourceOrderNo(sourceOrderNo)
                .build();
        membership.activate(now);
        return membership;
    }
}
