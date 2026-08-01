package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.CouponTemplateRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.CouponTemplateDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.CouponTemplateMapper;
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
public class CouponTemplateRepositoryImpl implements CouponTemplateRepository {
    private final CouponTemplateMapper mapper;

    @Override public Optional<CouponTemplate> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCouponTemplate(mapper.selectById(id)));
    }
    @Override public Optional<CouponTemplate> findByCode(String templateCode) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCouponTemplate(mapper.selectOne(
                Wrappers.lambdaQuery(CouponTemplateDO.class).eq(CouponTemplateDO::getTemplateCode, templateCode)
                        .eq(CouponTemplateDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public List<CouponTemplate> findByStatus(String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(CouponTemplateDO.class).eq(CouponTemplateDO::getDeleted, 0);
        if (status != null) q.eq(CouponTemplateDO::getStatus, status);
        q.orderByDesc(CouponTemplateDO::getCreateTime).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toCouponTemplate).toList();
    }
    @Override public long countByStatus(String status) {
        var q = Wrappers.lambdaQuery(CouponTemplateDO.class).eq(CouponTemplateDO::getDeleted, 0);
        if (status != null) q.eq(CouponTemplateDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public CouponTemplate save(CouponTemplate template) {
        CouponTemplateDO row = MarketingPersistenceConverter.toCouponTemplateDO(template);
        mapper.insert(row);
        return MarketingPersistenceConverter.toCouponTemplate(row);
    }
    @Override public void update(CouponTemplate template) {
        mapper.updateById(MarketingPersistenceConverter.toCouponTemplateDO(template));
    }

}
