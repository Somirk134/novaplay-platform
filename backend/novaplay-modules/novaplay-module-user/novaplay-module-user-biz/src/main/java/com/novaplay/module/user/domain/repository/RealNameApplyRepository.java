package com.novaplay.module.user.domain.repository;

import com.novaplay.module.user.domain.model.RealNameApply;
import com.novaplay.module.user.domain.model.vo.IdCardNo;

import java.util.Optional;

/**
 * Real-name apply repository (user_real_name_apply). Sensitive columns
 * are encrypted/hashes handled by the infrastructure codec.
 */
public interface RealNameApplyRepository {

    Optional<RealNameApply> findById(Long id);

    /**
     * Newest apply of the user regardless of status.
     */
    Optional<RealNameApply> findLatestByUserId(Long userId);

    /**
     * Whether another approved apply already claimed this ID card;
     * matching is done on the id_card_hash column by the implementation.
     */
    boolean existsApprovedByIdCard(IdCardNo idCard);

    RealNameApply save(RealNameApply apply);

    void update(RealNameApply apply);
}
