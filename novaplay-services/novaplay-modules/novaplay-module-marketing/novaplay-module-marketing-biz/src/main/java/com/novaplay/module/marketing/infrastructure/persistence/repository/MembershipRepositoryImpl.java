package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.MembershipRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.MembershipDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.MembershipMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class MembershipRepositoryImpl implements MembershipRepository {
    private final MembershipMapper mapper;

    @Override public Optional<Membership> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toMembership(mapper.selectById(id)));
    }
    @Override public Optional<Membership> findActiveByUserId(Long userId) {
        return Optional.ofNullable(MarketingPersistenceConverter.toMembership(mapper.selectOne(
                Wrappers.lambdaQuery(MembershipDO.class).eq(MembershipDO::getUserId, userId)
                        .eq(MembershipDO::getStatus, "ACTIVE").eq(MembershipDO::getDeleted, 0)
                        .orderByDesc(MembershipDO::getEndAt).last("LIMIT 1"))));
    }
    @Override public List<Membership> findByUserId(Long userId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(MembershipDO.class)
                        .eq(MembershipDO::getUserId, userId).eq(MembershipDO::getDeleted, 0)
                        .orderByDesc(MembershipDO::getCreateTime).last("LIMIT " + offset + "," + limit))
                .stream().map(MarketingPersistenceConverter::toMembership).toList();
    }
    @Override public long countByUserId(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(MembershipDO.class)
                .eq(MembershipDO::getUserId, userId).eq(MembershipDO::getDeleted, 0));
    }
    @Override public Membership save(Membership membership) {
        MembershipDO row = MarketingPersistenceConverter.toMembershipDO(membership);
        mapper.insert(row);
        return MarketingPersistenceConverter.toMembership(row);
    }
    @Override public void update(Membership membership) {
        mapper.updateById(MarketingPersistenceConverter.toMembershipDO(membership));
    }

}
