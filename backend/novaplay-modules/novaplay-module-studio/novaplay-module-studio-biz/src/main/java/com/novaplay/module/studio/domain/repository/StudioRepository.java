package com.novaplay.module.studio.domain.repository;

import com.novaplay.module.studio.domain.model.Studio;

import java.util.List;
import java.util.Optional;

public interface StudioRepository {
    Optional<Studio> findById(Long id);
    Optional<Studio> findByOwnerId(Long ownerId);
    Optional<Studio> findByStudioNo(String studioNo);
    boolean existsByOwnerId(Long ownerId);
    List<Studio> findActive(int limit);
    List<Studio> findRecommended(int limit);
    Studio save(Studio studio);
    void update(Studio studio);
}
