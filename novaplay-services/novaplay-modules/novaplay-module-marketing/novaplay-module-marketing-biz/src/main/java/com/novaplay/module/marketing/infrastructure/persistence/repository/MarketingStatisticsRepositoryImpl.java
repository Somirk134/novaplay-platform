package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.MarketingStatisticsRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.MarketingStatisticsDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.MarketingStatisticsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class MarketingStatisticsRepositoryImpl implements MarketingStatisticsRepository {
    private final MarketingStatisticsMapper mapper;

    @Override public Optional<MarketingStatistics> findByKey(StatisticsDimension dimension, String statKey,
                                                            String metricCode, java.time.LocalDate statDate) {
        var q = Wrappers.lambdaQuery(MarketingStatisticsDO.class)
                .eq(MarketingStatisticsDO::getStatDimension, dimension.name())
                .eq(MarketingStatisticsDO::getStatKey, statKey)
                .eq(MarketingStatisticsDO::getMetricCode, metricCode)
                .eq(MarketingStatisticsDO::getDeleted, 0);
        if (statDate != null) q.eq(MarketingStatisticsDO::getStatDate, statDate);
        else q.isNull(MarketingStatisticsDO::getStatDate);
        return Optional.ofNullable(MarketingPersistenceConverter.toStatistics(
                mapper.selectOne(q.last("LIMIT 1"))));
    }
    @Override public List<MarketingStatistics> findByDimension(StatisticsDimension dimension, java.time.LocalDate statDate) {
        var q = Wrappers.lambdaQuery(MarketingStatisticsDO.class)
                .eq(MarketingStatisticsDO::getStatDimension, dimension.name())
                .eq(MarketingStatisticsDO::getDeleted, 0);
        if (statDate != null) q.eq(MarketingStatisticsDO::getStatDate, statDate);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toStatistics).toList();
    }
    @Override public MarketingStatistics save(MarketingStatistics statistics) {
        MarketingStatisticsDO row = MarketingPersistenceConverter.toStatisticsDO(statistics);
        mapper.insert(row);
        return MarketingPersistenceConverter.toStatistics(row);
    }
    @Override public void update(MarketingStatistics statistics) {
        mapper.updateById(MarketingPersistenceConverter.toStatisticsDO(statistics));
    }

}
