package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.CampaignStatus;
import com.novaplay.module.operation.domain.model.Campaign;
import com.novaplay.module.operation.domain.repository.CampaignRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.CampaignDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.CampaignRuleDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.PrizeDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.CampaignMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.CampaignRuleMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.PrizeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class CampaignRepositoryImpl implements CampaignRepository {
    private final CampaignMapper mapper;
    private final CampaignRuleMapper ruleMapper;
    private final PrizeMapper prizeMapper;

    private Campaign load(CampaignDO row) {
        if (row == null) return null;
        List<CampaignRuleDO> rules = ruleMapper.selectList(Wrappers.lambdaQuery(CampaignRuleDO.class)
                .eq(CampaignRuleDO::getCampaignId, row.getId()).eq(CampaignRuleDO::getDeleted, 0));
        List<PrizeDO> prizes = prizeMapper.selectList(Wrappers.lambdaQuery(PrizeDO.class)
                .eq(PrizeDO::getCampaignId, row.getId()).eq(PrizeDO::getDeleted, 0));
        return OperationPersistenceConverter.toCampaign(row, rules, prizes);
    }

    @Override public Optional<Campaign> findById(Long id) { return Optional.ofNullable(load(mapper.selectById(id))); }

    @Override public Optional<Campaign> findByCode(String campaignCode) {
        CampaignDO row = mapper.selectOne(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getCampaignCode, campaignCode).eq(CampaignDO::getDeleted, 0));
        return Optional.ofNullable(load(row));
    }

    @Override public boolean existsByCode(String campaignCode) {
        return mapper.selectCount(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getCampaignCode, campaignCode).eq(CampaignDO::getDeleted, 0)) > 0;
    }

    @Override public List<Campaign> findOnline(int offset, int limit) {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectList(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getStatus, CampaignStatus.ONLINE.name())
                .eq(CampaignDO::getDeleted, 0)
                .le(CampaignDO::getStartAt, now).ge(CampaignDO::getEndAt, now)
                .orderByDesc(CampaignDO::getStartAt)
                .last("LIMIT " + offset + "," + limit))
                .stream().map(this::load).toList();
    }

    @Override public long countOnline() {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectCount(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getStatus, CampaignStatus.ONLINE.name())
                .eq(CampaignDO::getDeleted, 0)
                .le(CampaignDO::getStartAt, now).ge(CampaignDO::getEndAt, now));
    }

    @Override public Campaign save(Campaign campaign) {
        CampaignDO row = OperationPersistenceConverter.toCampaignDO(campaign);
        mapper.insert(row);
        Long id = row.getId();
        if (campaign.getRules() != null) {
            for (var rule : campaign.getRules()) {
                CampaignRuleDO rd = new CampaignRuleDO();
                rd.setCampaignId(id);
                rd.setRuleCode(rule.getRuleCode());
                rd.setRuleType(rule.getRuleType());
                rd.setRuleExprJson(rule.getRuleExprJson());
                rd.setSortOrder(rule.getSortOrder());
                rd.setStatus(rule.getStatus());
                ruleMapper.insert(rd);
            }
        }
        if (campaign.getPrizes() != null) {
            for (var prize : campaign.getPrizes()) {
                PrizeDO pd = new PrizeDO();
                pd.setCampaignId(id);
                pd.setPrizeCode(prize.getPrizeCode());
                pd.setPrizeName(prize.getPrizeName());
                pd.setPrizeType(prize.getPrizeType());
                pd.setPrizeValueJson(prize.getPrizeValueJson());
                pd.setSortOrder(prize.getSortOrder());
                pd.setStatus(prize.getStatus());
                prizeMapper.insert(pd);
            }
        }
        return findById(id).orElseThrow();
    }

    @Override public void update(Campaign campaign) {
        mapper.updateById(OperationPersistenceConverter.toCampaignDO(campaign));
    }
}
