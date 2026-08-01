package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.MarketingOutboxEventDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.MarketingOutboxEventMapper;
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
public class OutboxRepositoryImpl implements OutboxRepository {
    private final MarketingOutboxEventMapper mapper;

    @Override public MarketingOutboxEvent save(MarketingOutboxEvent event) {
        MarketingOutboxEventDO row = MarketingPersistenceConverter.toOutboxDO(event);
        mapper.insert(row);
        return MarketingOutboxEvent.builder().id(row.getId()).eventId(event.getEventId())
                .aggregateType(event.getAggregateType()).aggregateId(event.getAggregateId())
                .eventType(event.getEventType()).routingKey(event.getRoutingKey()).payload(event.getPayload())
                .status(event.getStatus()).retryCount(event.getRetryCount())
                .nextRetryAt(event.getNextRetryAt()).sentAt(event.getSentAt()).lastError(event.getLastError()).build();
    }
    @Override public void update(MarketingOutboxEvent event) {
        mapper.updateById(MarketingPersistenceConverter.toOutboxDO(event));
    }
    @Override public List<MarketingOutboxEvent> findPending(java.time.LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(MarketingOutboxEventDO.class)
                .eq(MarketingOutboxEventDO::getStatus, "PENDING")
                .and(w -> w.isNull(MarketingOutboxEventDO::getNextRetryAt)
                        .or().le(MarketingOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(MarketingOutboxEventDO::getCreateTime).last("LIMIT " + limit))
                .stream().map(MarketingPersistenceConverter::toOutbox).toList();
    }

}
