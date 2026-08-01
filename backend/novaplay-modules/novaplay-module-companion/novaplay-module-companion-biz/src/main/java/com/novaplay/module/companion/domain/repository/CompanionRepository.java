package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.Companion;

import java.util.List;
import java.util.Optional;

public interface CompanionRepository {
    Optional<Companion> findById(Long id);
    Optional<Companion> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    List<Companion> findCertified(int limit);
    Companion save(Companion companion);
    void update(Companion companion);
}
