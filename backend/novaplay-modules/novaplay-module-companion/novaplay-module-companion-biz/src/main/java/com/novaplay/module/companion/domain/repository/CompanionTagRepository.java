package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionTag;
import com.novaplay.module.companion.domain.model.TagRelation;

import java.util.List;
import java.util.Optional;

public interface CompanionTagRepository {
    Optional<CompanionTag> findById(Long id);
    List<CompanionTag> findAllEnabled();
    List<TagRelation> findRelationsByTarget(String targetType, Long targetId);
    CompanionTag save(CompanionTag tag);
    TagRelation saveRelation(TagRelation relation);
    void deleteRelation(Long relationId);
}
