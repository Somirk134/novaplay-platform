package com.novaplay.module.operation.domain.model;

public final class RecommendationSlotFactory {
    private RecommendationSlotFactory() {}

    public static RecommendationSlot create(String slotCode, String slotName) {
        return RecommendationSlot.create(slotCode, slotName);
    }
}
