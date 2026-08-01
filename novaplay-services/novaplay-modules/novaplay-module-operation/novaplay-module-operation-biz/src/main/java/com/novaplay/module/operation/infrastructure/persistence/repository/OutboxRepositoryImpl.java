package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.OutboxStatus;
import com.novaplay.module.operation.domain.model.OperationOutboxEvent;
import com.novaplay.module.operation.domain.repository.OutboxRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.OperationOutboxEventDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.OperationOutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class OutboxRepositoryImpl implements OutboxRepository {
    private final OperationOutboxEventMapper mapper;

    @Override public OperationOutboxEvent save(OperationOutboxEvent event) {
        OperationOutboxEventDO row = OperationPersistenceConverter.toOutboxDO(event);
        mapper.insert(row);
        return OperationOutboxEvent.builder().id(row.getId()).eventId(event.getEventId())
                .eventType(event.getEventType()).routingKey(event.getRoutingKey())
                .payloadJson(event.getPayloadJson()).status(event.getStatus())
                .retryCount(event.getRetryCount()).nextRetryAt(event.getNextRetryAt())
                .sentAt(event.getSentAt()).errorMessage(event.getErrorMessage()).build();
    }

    @Override public void update(OperationOutboxEvent event) {
        mapper.updateById(OperationPersistenceConverter.toOutboxDO(event));
    }

    @Override public List<OperationOutboxEvent> findPending(LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(OperationOutboxEventDO.class)
                .eq(OperationOutboxEventDO::getStatus, OutboxStatus.PENDING.name())
                .and(w -> w.isNull(OperationOutboxEventDO::getNextRetryAt)
                        .or().le(OperationOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(OperationOutboxEventDO::getCreateTime)
                .last("LIMIT " + limit))
                .stream().map(OperationPersistenceConverter::toOutbox).toList();
    }
}
