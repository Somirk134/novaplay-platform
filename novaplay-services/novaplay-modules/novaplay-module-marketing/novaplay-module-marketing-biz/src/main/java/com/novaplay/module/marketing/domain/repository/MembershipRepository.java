package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.Membership;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository {

    Optional<Membership> findById(Long id);

    Optional<Membership> findActiveByUserId(Long userId);

    List<Membership> findByUserId(Long userId, int offset, int limit);

    long countByUserId(Long userId);

    Membership save(Membership membership);

    void update(Membership membership);
}
