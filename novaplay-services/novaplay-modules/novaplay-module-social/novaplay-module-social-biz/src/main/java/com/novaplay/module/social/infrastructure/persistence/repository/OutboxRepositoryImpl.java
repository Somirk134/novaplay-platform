package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.OutboxRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialOutboxEventDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialOutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class OutboxRepositoryImpl implements OutboxRepository {
    private final SocialOutboxEventMapper mapper;

    @Override public SocialOutboxEvent save(SocialOutboxEvent event) {
        SocialOutboxEventDO row = SocialPersistenceConverter.toOutboxDO(event);
        mapper.insert(row);
        return SocialOutboxEvent.builder().id(row.getId()).eventId(event.getEventId())
                .eventType(event.getEventType()).routingKey(event.getRoutingKey())
                .payloadJson(event.getPayloadJson()).status(event.getStatus())
                .retryCount(event.getRetryCount()).nextRetryAt(event.getNextRetryAt()).build();
    }
    @Override public void update(SocialOutboxEvent event) {
        mapper.updateById(SocialPersistenceConverter.toOutboxDO(event));
    }
    @Override public List<SocialOutboxEvent> findPending(LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialOutboxEventDO.class)
                .eq(SocialOutboxEventDO::getStatus, "PENDING")
                .and(w -> w.isNull(SocialOutboxEventDO::getNextRetryAt).or().le(SocialOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(SocialOutboxEventDO::getCreateTime).last("LIMIT " + limit))
                .stream().map(SocialPersistenceConverter::toOutbox).toList();
    }

}
