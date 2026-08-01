package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.RecommendSlotStatus;
import com.novaplay.module.operation.domain.model.RecommendItem;
import com.novaplay.module.operation.domain.model.RecommendationSlot;
import java.time.LocalDateTime;

public final class RecommendationSlotSpecification {
    private RecommendationSlotSpecification() {}

    public static boolean isItemActive(RecommendItem item, LocalDateTime now) {
        if (item == null || !"ONLINE".equals(item.getStatus())) return false;
        if (item.getTimeWindow() == null) return true;
        return item.getTimeWindow().contains(now);
    }

    public static boolean isEnabled(RecommendationSlot slot) {
        return slot != null && !slot.isDeleted() && slot.getStatus() == RecommendSlotStatus.ENABLED;
    }
}
