package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.enums.OutboxStatus;
import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import com.novaplay.module.search.domain.repository.SearchOutboxRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchOutboxEventDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchOutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class SearchOutboxRepositoryImpl implements SearchOutboxRepository {
    private final SearchOutboxEventMapper mapper;

    @Override
    public SearchOutboxEvent save(SearchOutboxEvent event) {
        SearchOutboxEventDO d = SearchPersistenceConverter.toOutboxDO(event);
        mapper.insert(d);
        return SearchPersistenceConverter.toOutboxDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(SearchOutboxEvent event) {
        SearchOutboxEventDO d = SearchPersistenceConverter.toOutboxDO(event);
        d.setId(event.getId());
        mapper.updateById(d);
    }

    @Override
    public List<SearchOutboxEvent> findPending(LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SearchOutboxEventDO.class)
                .eq(SearchOutboxEventDO::getStatus, OutboxStatus.PENDING.name())
                .and(w -> w.isNull(SearchOutboxEventDO::getNextRetryAt)
                        .or().le(SearchOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(SearchOutboxEventDO::getCreateTime)
                .last("LIMIT " + limit))
                .stream().map(SearchPersistenceConverter::toOutboxDomain).toList();
    }
}
