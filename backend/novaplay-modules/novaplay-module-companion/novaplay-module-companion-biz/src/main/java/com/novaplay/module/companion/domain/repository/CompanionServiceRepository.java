package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionService;

import java.util.List;
import java.util.Optional;

public interface CompanionServiceRepository {
    Optional<CompanionService> findById(Long id);
    List<CompanionService> findByCompanionId(Long companionId);
    CompanionService save(CompanionService service);
    void update(CompanionService service);
}
