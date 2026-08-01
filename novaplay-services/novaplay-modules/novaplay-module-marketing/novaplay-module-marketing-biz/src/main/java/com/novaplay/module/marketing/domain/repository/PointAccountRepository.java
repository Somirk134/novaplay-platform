package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.PointAccount;

import java.util.Optional;

public interface PointAccountRepository {

    Optional<PointAccount> findById(Long id);

    Optional<PointAccount> findByUserId(Long userId);

    PointAccount save(PointAccount account);

    void update(PointAccount account);
}
