package com.novaplay.module.studio.domain.model;

import com.novaplay.module.studio.domain.enums.StudioStatus;
import com.novaplay.module.studio.domain.model.vo.StudioName;
import com.novaplay.module.studio.domain.model.vo.StudioNo;

public final class StudioFactory {

    private StudioFactory() {
    }

    public static Studio createPending(Long ownerId, StudioNo studioNo, StudioName studioName) {
        return Studio.builder()
                .ownerId(ownerId)
                .studioNo(studioNo)
                .studioName(studioName)
                .status(StudioStatus.PENDING)
                .level(1)
                .memberCount(0)
                .totalIncome(0L)
                .build();
    }
}
