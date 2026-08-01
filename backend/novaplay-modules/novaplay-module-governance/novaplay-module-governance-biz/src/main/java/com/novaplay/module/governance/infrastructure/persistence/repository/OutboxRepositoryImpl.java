package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.repository.OutboxRepository;
import com.novaplay.module.governance.infrastructure.converter.ReportPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovOutboxEventDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovOutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@Profile("!standalone")
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class OutboxRepositoryImpl implements OutboxRepository {

    private final GovOutboxEventMapper mapper;

    @Override
    public GovOutboxEvent save(GovOutboxEvent event) {
        GovOutboxEventDO row = ReportPersistenceConverter.toOutboxDO(event);
        mapper.insert(row);
        return GovOutboxEvent.builder()
                .id(row.getId())
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .routingKey(event.getRoutingKey())
                .payloadJson(event.getPayloadJson())
                .aggregateType(event.getAggregateType())
                .aggregateId(event.getAggregateId())
                .status(event.getStatus())
                .retryCount(event.getRetryCount())
                .nextRetryAt(event.getNextRetryAt())
                .build();
    }

    @Override
    public void update(GovOutboxEvent event) {
        mapper.updateById(ReportPersistenceConverter.toOutboxDO(event));
    }

    @Override
    public List<GovOutboxEvent> findPending(LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(GovOutboxEventDO.class)
                .eq(GovOutboxEventDO::getStatus, GovOutboxStatus.PENDING.name())
                .and(w -> w.isNull(GovOutboxEventDO::getNextRetryAt)
                        .or().le(GovOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(GovOutboxEventDO::getCreateTime)
                .last("LIMIT " + limit))
                .stream()
                .map(ReportPersistenceConverter::toOutbox)
                .toList();
    }
}
