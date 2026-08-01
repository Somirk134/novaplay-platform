package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.PointAccountRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.PointAccountDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.PointAccountMapper;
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
public class PointAccountRepositoryImpl implements PointAccountRepository {
    private final PointAccountMapper mapper;

    @Override public Optional<PointAccount> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toPointAccount(mapper.selectById(id)));
    }
    @Override public Optional<PointAccount> findByUserId(Long userId) {
        return Optional.ofNullable(MarketingPersistenceConverter.toPointAccount(mapper.selectOne(
                Wrappers.lambdaQuery(PointAccountDO.class).eq(PointAccountDO::getUserId, userId)
                        .eq(PointAccountDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public PointAccount save(PointAccount account) {
        PointAccountDO row = MarketingPersistenceConverter.toPointAccountDO(account);
        mapper.insert(row);
        return MarketingPersistenceConverter.toPointAccount(row);
    }
    @Override public void update(PointAccount account) {
        mapper.updateById(MarketingPersistenceConverter.toPointAccountDO(account));
    }

}
