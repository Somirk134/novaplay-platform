package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.enums.TagStatus;
import com.novaplay.module.companion.domain.model.CompanionTag;
import com.novaplay.module.companion.domain.model.TagRelation;
import com.novaplay.module.companion.domain.repository.CompanionTagRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionTagDO;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionTagRelationDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionTagMapper;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionTagRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionTagRepositoryImpl implements CompanionTagRepository {

    private final CompanionTagMapper tagMapper;
    private final CompanionTagRelationMapper relationMapper;

    @Override
    public Optional<CompanionTag> findById(Long id) {
        return Optional.ofNullable(tagMapper.selectById(id))
                .map(CompanionPersistenceConverter::toTagDomain);
    }

    @Override
    public List<CompanionTag> findAllEnabled() {
        return tagMapper.selectList(Wrappers.lambdaQuery(CompanionTagDO.class)
                        .eq(CompanionTagDO::getStatus, TagStatus.ENABLED.name()))
                .stream().map(CompanionPersistenceConverter::toTagDomain).toList();
    }

    @Override
    public List<TagRelation> findRelationsByTarget(String targetType, Long targetId) {
        return relationMapper.selectList(Wrappers.lambdaQuery(CompanionTagRelationDO.class)
                        .eq(CompanionTagRelationDO::getTargetType, targetType)
                        .eq(CompanionTagRelationDO::getTargetId, targetId))
                .stream().map(CompanionPersistenceConverter::toTagRelationDomain).toList();
    }

    @Override
    public CompanionTag save(CompanionTag tag) {
        CompanionTagDO d = CompanionPersistenceConverter.toTagDO(tag);
        tagMapper.insert(d);
        return CompanionPersistenceConverter.toTagDomain(tagMapper.selectById(d.getId()));
    }

    @Override
    public TagRelation saveRelation(TagRelation relation) {
        CompanionTagRelationDO d = CompanionPersistenceConverter.toTagRelationDO(relation);
        relationMapper.insert(d);
        return CompanionPersistenceConverter.toTagRelationDomain(relationMapper.selectById(d.getId()));
    }

    @Override
    public void deleteRelation(Long relationId) {
        relationMapper.deleteById(relationId);
    }
}
