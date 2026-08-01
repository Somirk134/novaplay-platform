package com.novaplay.module.studio.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.MemberStatus;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.infrastructure.converter.StudioPersistenceConverter;
import com.novaplay.module.studio.infrastructure.persistence.dataobject.StudioMemberDO;
import com.novaplay.module.studio.infrastructure.persistence.mapper.StudioMemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class StudioMemberRepositoryImpl implements StudioMemberRepository {

    private final StudioMemberMapper mapper;

    @Override
    public Optional<StudioMember> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(StudioPersistenceConverter::toMemberDomain);
    }

    @Override
    public Optional<StudioMember> findByStudioIdAndCompanionId(Long studioId, Long companionId) {
        StudioMemberDO d = mapper.selectOne(Wrappers.lambdaQuery(StudioMemberDO.class)
                .eq(StudioMemberDO::getStudioId, studioId)
                .eq(StudioMemberDO::getCompanionId, companionId)
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(StudioPersistenceConverter::toMemberDomain);
    }

    @Override
    public List<StudioMember> findByStudioId(Long studioId) {
        return mapper.selectList(Wrappers.lambdaQuery(StudioMemberDO.class)
                        .eq(StudioMemberDO::getStudioId, studioId)
                        .orderByAsc(StudioMemberDO::getJoinedAt))
                .stream().map(StudioPersistenceConverter::toMemberDomain).toList();
    }

    @Override
    public List<StudioMember> findActiveByStudioId(Long studioId) {
        return mapper.selectList(Wrappers.lambdaQuery(StudioMemberDO.class)
                        .eq(StudioMemberDO::getStudioId, studioId)
                        .eq(StudioMemberDO::getStatus, MemberStatus.ACTIVE.name()))
                .stream().map(StudioPersistenceConverter::toMemberDomain).toList();
    }

    @Override
    public Optional<StudioMember> findActiveByCompanionId(Long companionId) {
        StudioMemberDO d = mapper.selectOne(Wrappers.lambdaQuery(StudioMemberDO.class)
                .eq(StudioMemberDO::getCompanionId, companionId)
                .eq(StudioMemberDO::getStatus, MemberStatus.ACTIVE.name())
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(StudioPersistenceConverter::toMemberDomain);
    }

    @Override
    public Optional<StudioMember> findOwnerByStudioId(Long studioId) {
        StudioMemberDO d = mapper.selectOne(Wrappers.lambdaQuery(StudioMemberDO.class)
                .eq(StudioMemberDO::getStudioId, studioId)
                .eq(StudioMemberDO::getRole, MemberRole.OWNER.name())
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(StudioPersistenceConverter::toMemberDomain);
    }

    @Override
    public StudioMember save(StudioMember member) {
        StudioMemberDO d = StudioPersistenceConverter.toMemberDO(member);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(StudioMember member) {
        StudioMemberDO d = StudioPersistenceConverter.toMemberDO(member);
        d.setId(member.getId());
        mapper.updateById(d);
    }
}
