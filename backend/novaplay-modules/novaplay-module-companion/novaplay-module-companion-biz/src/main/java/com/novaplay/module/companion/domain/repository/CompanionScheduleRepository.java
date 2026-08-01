package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionSchedule;

import java.util.List;
import java.util.Optional;

public interface CompanionScheduleRepository {
    Optional<CompanionSchedule> findById(Long id);
    List<CompanionSchedule> findByCompanionId(Long companionId);
    CompanionSchedule save(CompanionSchedule schedule);
    void update(CompanionSchedule schedule);
}
