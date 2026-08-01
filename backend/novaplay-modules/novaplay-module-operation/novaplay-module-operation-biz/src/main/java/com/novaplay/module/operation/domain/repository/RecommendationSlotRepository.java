package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.RecommendationSlot;
import java.util.Optional;

public interface RecommendationSlotRepository {
    Optional<RecommendationSlot> findBySlotCode(String slotCode);
    Optional<RecommendationSlot> findById(Long id);
    RecommendationSlot save(RecommendationSlot slot);
    void update(RecommendationSlot slot);
}
