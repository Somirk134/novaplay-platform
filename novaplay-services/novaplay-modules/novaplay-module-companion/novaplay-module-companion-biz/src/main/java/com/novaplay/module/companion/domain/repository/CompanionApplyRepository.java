package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.enums.ApplyStatus;

import java.util.List;
import java.util.Optional;

public interface CompanionApplyRepository {
    Optional<CompanionApply> findById(Long id);
    Optional<CompanionApply> findPendingByUserId(Long userId);
    List<CompanionApply> search(ApplyStatus status, Long userId, String applyNo, int offset, int limit);
    long count(ApplyStatus status, Long userId, String applyNo);
    CompanionApply save(CompanionApply apply);
    void update(CompanionApply apply);
}
