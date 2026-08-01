package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.model.GrowthLevel;

import java.util.List;
import java.util.Optional;

public interface GrowthLevelRepository {

    Optional<GrowthLevel> findById(Long id);

    Optional<GrowthLevel> findByCode(String levelCode, GrowthOwnerType ownerType);

    List<GrowthLevel> findByOwnerType(GrowthOwnerType ownerType);

    GrowthLevel save(GrowthLevel level);

    void update(GrowthLevel level);
}
