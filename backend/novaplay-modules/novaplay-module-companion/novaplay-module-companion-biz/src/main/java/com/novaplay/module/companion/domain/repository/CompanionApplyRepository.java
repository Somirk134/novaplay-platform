package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionApply;

import java.util.Optional;

public interface CompanionApplyRepository {
    Optional<CompanionApply> findById(Long id);
    Optional<CompanionApply> findPendingByUserId(Long userId);
    CompanionApply save(CompanionApply apply);
    void update(CompanionApply apply);
}
