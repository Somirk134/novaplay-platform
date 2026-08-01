package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;

public final class CompanionFactory {

    private CompanionFactory() {
    }

    public static Companion createPending(Long userId, CompanionNo companionNo) {
        return Companion.builder()
                .userId(userId)
                .companionNo(companionNo)
                .status(CompanionStatus.PENDING)
                .companionLevel(1)
                .recommended(false)
                .build();
    }
}
