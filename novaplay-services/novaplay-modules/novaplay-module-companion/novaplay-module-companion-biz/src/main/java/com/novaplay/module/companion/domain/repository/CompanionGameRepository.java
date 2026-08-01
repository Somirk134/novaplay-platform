package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionGame;

import java.util.List;
import java.util.Optional;

public interface CompanionGameRepository {
    Optional<CompanionGame> findById(Long id);
    List<CompanionGame> findByCompanionId(Long companionId);
    Optional<CompanionGame> findByCompanionIdAndGameId(Long companionId, Long gameId);
    CompanionGame save(CompanionGame game);
    void update(CompanionGame game);
}
