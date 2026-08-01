package com.novaplay.module.studio.domain.repository;

import com.novaplay.module.studio.domain.model.StudioApply;

import java.util.Optional;

public interface StudioApplyRepository {
    Optional<StudioApply> findById(Long id);
    Optional<StudioApply> findPendingByUserId(Long userId);
    StudioApply save(StudioApply apply);
    void update(StudioApply apply);
}
