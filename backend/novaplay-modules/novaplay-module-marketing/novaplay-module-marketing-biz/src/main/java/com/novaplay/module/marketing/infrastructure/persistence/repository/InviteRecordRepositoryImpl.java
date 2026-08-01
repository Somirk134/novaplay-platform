package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.InviteRecordRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.InviteRecordDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.InviteRecordMapper;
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
public class InviteRecordRepositoryImpl implements InviteRecordRepository {
    private final InviteRecordMapper mapper;

    @Override public Optional<InviteRecord> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toInviteRecord(mapper.selectById(id)));
    }
    @Override public Optional<InviteRecord> findByInviteCode(String inviteCode) {
        return Optional.ofNullable(MarketingPersistenceConverter.toInviteRecord(mapper.selectOne(
                Wrappers.lambdaQuery(InviteRecordDO.class).eq(InviteRecordDO::getInviteCode, inviteCode)
                        .eq(InviteRecordDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public Optional<InviteRecord> findByInviteeId(Long inviteeId) {
        return Optional.ofNullable(MarketingPersistenceConverter.toInviteRecord(mapper.selectOne(
                Wrappers.lambdaQuery(InviteRecordDO.class).eq(InviteRecordDO::getInviteeId, inviteeId)
                        .eq(InviteRecordDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public long countByInviterSince(Long inviterId, java.time.LocalDateTime since) {
        var q = Wrappers.lambdaQuery(InviteRecordDO.class).eq(InviteRecordDO::getInviterId, inviterId)
                .eq(InviteRecordDO::getDeleted, 0);
        if (since != null) q.ge(InviteRecordDO::getInvitedAt, since);
        return mapper.selectCount(q);
    }
    @Override public List<InviteRecord> findByInviterId(Long inviterId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(InviteRecordDO.class).eq(InviteRecordDO::getInviterId, inviterId)
                .eq(InviteRecordDO::getDeleted, 0);
        if (status != null) q.eq(InviteRecordDO::getStatus, status);
        q.orderByDesc(InviteRecordDO::getInvitedAt).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toInviteRecord).toList();
    }
    @Override public long countByInviterId(Long inviterId, String status) {
        var q = Wrappers.lambdaQuery(InviteRecordDO.class).eq(InviteRecordDO::getInviterId, inviterId)
                .eq(InviteRecordDO::getDeleted, 0);
        if (status != null) q.eq(InviteRecordDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public InviteRecord save(InviteRecord record) {
        InviteRecordDO row = MarketingPersistenceConverter.toInviteRecordDO(record);
        mapper.insert(row);
        return MarketingPersistenceConverter.toInviteRecord(row);
    }
    @Override public void update(InviteRecord record) {
        mapper.updateById(MarketingPersistenceConverter.toInviteRecordDO(record));
    }

}
