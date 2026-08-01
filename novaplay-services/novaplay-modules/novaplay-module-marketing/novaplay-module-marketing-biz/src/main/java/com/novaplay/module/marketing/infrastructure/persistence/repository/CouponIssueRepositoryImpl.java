package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.CouponIssueRepository;
import com.novaplay.module.marketing.infrastructure.converter.MarketingPersistenceConverter;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.CouponIssueDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.CouponIssueMapper;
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
public class CouponIssueRepositoryImpl implements CouponIssueRepository {
    private final CouponIssueMapper mapper;

    @Override public Optional<CouponIssue> findById(Long id) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCouponIssue(mapper.selectById(id)));
    }
    @Override public Optional<CouponIssue> findByCode(String issueCode) {
        return Optional.ofNullable(MarketingPersistenceConverter.toCouponIssue(mapper.selectOne(
                Wrappers.lambdaQuery(CouponIssueDO.class).eq(CouponIssueDO::getIssueCode, issueCode)
                        .eq(CouponIssueDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public List<CouponIssue> findByTemplateId(Long templateId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(CouponIssueDO.class).eq(CouponIssueDO::getTemplateId, templateId)
                .eq(CouponIssueDO::getDeleted, 0);
        if (status != null) q.eq(CouponIssueDO::getStatus, status);
        q.orderByDesc(CouponIssueDO::getCreateTime).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(MarketingPersistenceConverter::toCouponIssue).toList();
    }
    @Override public long countByTemplateId(Long templateId, String status) {
        var q = Wrappers.lambdaQuery(CouponIssueDO.class).eq(CouponIssueDO::getTemplateId, templateId)
                .eq(CouponIssueDO::getDeleted, 0);
        if (status != null) q.eq(CouponIssueDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public List<CouponIssue> findByCampaignId(Long campaignId) {
        return mapper.selectList(Wrappers.lambdaQuery(CouponIssueDO.class)
                        .eq(CouponIssueDO::getCampaignId, campaignId).eq(CouponIssueDO::getDeleted, 0))
                .stream().map(MarketingPersistenceConverter::toCouponIssue).toList();
    }
    @Override public CouponIssue save(CouponIssue issue) {
        CouponIssueDO row = MarketingPersistenceConverter.toCouponIssueDO(issue);
        mapper.insert(row);
        return MarketingPersistenceConverter.toCouponIssue(row);
    }
    @Override public void update(CouponIssue issue) {
        mapper.updateById(MarketingPersistenceConverter.toCouponIssueDO(issue));
    }

}
