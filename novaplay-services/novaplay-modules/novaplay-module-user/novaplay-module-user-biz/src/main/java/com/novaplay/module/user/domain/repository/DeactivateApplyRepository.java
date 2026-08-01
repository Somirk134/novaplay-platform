package com.novaplay.module.user.domain.repository;

import com.novaplay.module.user.domain.model.DeactivateApply;

import java.util.Optional;

/**
 * Deactivation apply repository (user_deactivate_apply).
 */
public interface DeactivateApplyRepository {

    Optional<DeactivateApply> findById(Long id);

    /**
     * The user's PENDING/COOLING apply if any; at most one may be
     * ongoing at a time.
     */
    Optional<DeactivateApply> findOngoingByUserId(Long userId);

    DeactivateApply save(DeactivateApply apply);

    void update(DeactivateApply apply);
}
