package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.OnlineStatus;

import java.util.Optional;

public interface OnlineStatusRepository {
    Optional<OnlineStatus> findByCompanionId(Long companionId);
    OnlineStatus save(OnlineStatus status);
    void update(OnlineStatus status);
}
