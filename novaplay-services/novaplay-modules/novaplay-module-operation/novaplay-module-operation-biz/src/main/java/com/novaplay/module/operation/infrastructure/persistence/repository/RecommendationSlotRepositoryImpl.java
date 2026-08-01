package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.model.RecommendationSlot;
import com.novaplay.module.operation.domain.repository.RecommendationSlotRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.RecommendItemDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.RecommendSlotDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.RecommendItemMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.RecommendSlotMapper;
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
public class RecommendationSlotRepositoryImpl implements RecommendationSlotRepository {
    private final RecommendSlotMapper slotMapper;
    private final RecommendItemMapper itemMapper;

    private RecommendationSlot load(RecommendSlotDO slot) {
        if (slot == null) return null;
        List<RecommendItemDO> items = itemMapper.selectList(Wrappers.lambdaQuery(RecommendItemDO.class)
                .eq(RecommendItemDO::getSlotId, slot.getId()).eq(RecommendItemDO::getDeleted, 0)
                .orderByAsc(RecommendItemDO::getSortOrder));
        return OperationPersistenceConverter.toRecommendSlot(slot, items);
    }

    @Override public Optional<RecommendationSlot> findBySlotCode(String slotCode) {
        RecommendSlotDO slot = slotMapper.selectOne(Wrappers.lambdaQuery(RecommendSlotDO.class)
                .eq(RecommendSlotDO::getSlotCode, slotCode).eq(RecommendSlotDO::getDeleted, 0));
        return Optional.ofNullable(load(slot));
    }

    @Override public Optional<RecommendationSlot> findById(Long id) {
        return Optional.ofNullable(load(slotMapper.selectById(id)));
    }

    @Override public RecommendationSlot save(RecommendationSlot slot) {
        RecommendSlotDO row = new RecommendSlotDO();
        row.setSlotCode(slot.getSlotCode());
        row.setSlotName(slot.getSlotName());
        row.setStatus(slot.getStatus().name());
        row.setDescription(slot.getDescription());
        row.setExtJson(slot.getExtJson());
        row.setDeleted(0);
        slotMapper.insert(row);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(RecommendationSlot slot) {
        RecommendSlotDO row = new RecommendSlotDO();
        row.setId(slot.getId());
        row.setSlotCode(slot.getSlotCode());
        row.setSlotName(slot.getSlotName());
        row.setStatus(slot.getStatus().name());
        row.setDescription(slot.getDescription());
        row.setExtJson(slot.getExtJson());
        row.setDeleted(slot.isDeleted() ? 1 : 0);
        slotMapper.updateById(row);
        itemMapper.delete(Wrappers.lambdaQuery(RecommendItemDO.class).eq(RecommendItemDO::getSlotId, slot.getId()));
        if (slot.getItems() != null) {
            for (var item : slot.getItems()) {
                RecommendItemDO d = new RecommendItemDO();
                d.setSlotId(slot.getId());
                d.setTargetType(item.getTargetRef().getTargetType());
                d.setTargetId(item.getTargetRef().getTargetId());
                d.setTitle(item.getTitle());
                d.setCoverUrl(item.getCoverUrl());
                d.setSortOrder(item.getSortOrder());
                if (item.getTimeWindow() != null) {
                    d.setStartAt(item.getTimeWindow().getStartAt());
                    d.setEndAt(item.getTimeWindow().getEndAt());
                }
                d.setStatus(item.getStatus());
                d.setExtJson(item.getExtJson());
                itemMapper.insert(d);
            }
        }
    }
}
