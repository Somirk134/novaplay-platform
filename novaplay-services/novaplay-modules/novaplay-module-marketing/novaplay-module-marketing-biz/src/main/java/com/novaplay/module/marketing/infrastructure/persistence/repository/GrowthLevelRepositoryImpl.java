package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.GrowthLevelRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.GrowthLevelDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.GrowthLevelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class GrowthLevelRepositoryImpl implements GrowthLevelRepository {
    private final GrowthLevelMapper mapper;

    @Override public Optional<GrowthLevel> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toGrowthLevel(mapper.selectById(id)));
    }
    @Override public Optional<GrowthLevel> findByCode(String levelCode, GrowthOwnerType ownerType) {
        return Optional.ofNullable(MarketingPersistenceConverter.toGrowthLevel(mapper.selectOne(
                Wrappers.lambdaQuery(GrowthLevelDO.class).eq(GrowthLevelDO::getLevelCode, levelCode)
                        .eq(GrowthLevelDO::getOwnerType, ownerType.name()).eq(GrowthLevelDO::getDeleted, 0)
                        .last("LIMIT 1"))));
    }
    @Override public List<GrowthLevel> findByOwnerType(GrowthOwnerType ownerType) {
        return mapper.selectList(Wrappers.lambdaQuery(GrowthLevelDO.class)
                        .eq(GrowthLevelDO::getOwnerType, ownerType.name()).eq(GrowthLevelDO::getDeleted, 0)
                        .orderByAsc(GrowthLevelDO::getSortOrder))
                .stream().map(MarketingPersistenceConverter::toGrowthLevel).toList();
    }
    @Override public GrowthLevel save(GrowthLevel level) {
        GrowthLevelDO row = MarketingPersistenceConverter.toGrowthLevelDO(level);
        mapper.insert(row);
        return MarketingPersistenceConverter.toGrowthLevel(row);
    }
    @Override public void update(GrowthLevel level) {
        mapper.updateById(MarketingPersistenceConverter.toGrowthLevelDO(level));
    }

}
