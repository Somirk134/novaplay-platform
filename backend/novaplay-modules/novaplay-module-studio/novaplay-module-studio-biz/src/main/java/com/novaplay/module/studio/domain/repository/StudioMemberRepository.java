package com.novaplay.module.studio.domain.repository;

import com.novaplay.module.studio.domain.model.StudioMember;

import java.util.List;
import java.util.Optional;

public interface StudioMemberRepository {
    Optional<StudioMember> findById(Long id);
    Optional<StudioMember> findByStudioIdAndCompanionId(Long studioId, Long companionId);
    List<StudioMember> findByStudioId(Long studioId);
    List<StudioMember> findActiveByStudioId(Long studioId);
    Optional<StudioMember> findActiveByCompanionId(Long companionId);
    Optional<StudioMember> findOwnerByStudioId(Long studioId);
    StudioMember save(StudioMember member);
    void update(StudioMember member);
}
