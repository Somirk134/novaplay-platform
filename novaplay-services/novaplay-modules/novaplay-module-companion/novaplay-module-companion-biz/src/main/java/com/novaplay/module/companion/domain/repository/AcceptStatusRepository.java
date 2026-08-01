package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.AcceptStatus;

import java.util.Optional;

public interface AcceptStatusRepository {
    Optional<AcceptStatus> findByCompanionId(Long companionId);
    AcceptStatus save(AcceptStatus status);
    void update(AcceptStatus status);
}
