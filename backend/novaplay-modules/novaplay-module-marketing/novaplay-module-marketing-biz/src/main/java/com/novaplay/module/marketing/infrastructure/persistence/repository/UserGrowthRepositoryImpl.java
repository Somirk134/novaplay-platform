package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.UserGrowthRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.UserGrowthDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.UserGrowthMapper;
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
public class UserGrowthRepositoryImpl implements UserGrowthRepository {
    private final UserGrowthMapper mapper;

    @Override public Optional<UserGrowth> findByUserId(Long userId, GrowthOwnerType ownerType) {
        return Optional.ofNullable(MarketingPersistenceConverter.toUserGrowth(mapper.selectOne(
                Wrappers.lambdaQuery(UserGrowthDO.class).eq(UserGrowthDO::getUserId, userId)
                        .eq(UserGrowthDO::getOwnerType, ownerType.name()).eq(UserGrowthDO::getDeleted, 0)
                        .last("LIMIT 1"))));
    }
    @Override public UserGrowth save(UserGrowth userGrowth) {
        UserGrowthDO row = MarketingPersistenceConverter.toUserGrowthDO(userGrowth);
        mapper.insert(row);
        return MarketingPersistenceConverter.toUserGrowth(row);
    }
    @Override public void update(UserGrowth userGrowth) {
        mapper.updateById(MarketingPersistenceConverter.toUserGrowthDO(userGrowth));
    }

}
