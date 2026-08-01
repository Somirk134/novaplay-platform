# Continuation part 2 - repository impls through write

# ==================== REPOSITORY IMPLS ====================
add_main("infrastructure/persistence/repository/BannerRepositoryImpl.java", J("""
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.BannerDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class BannerRepositoryImpl implements BannerRepository {
    private final BannerMapper mapper;

    @Override public Optional<Banner> findById(Long id) {
        BannerDO row = mapper.selectById(id);
        return Optional.ofNullable(OperationPersistenceConverter.toBanner(row));
    }

    @Override public List<Banner> findBySlot(String slotCode) {
        return mapper.selectList(Wrappers.lambdaQuery(BannerDO.class)
                .eq(BannerDO::getSlotCode, slotCode)
                .eq(BannerDO::getDeleted, false)
                .orderByAsc(BannerDO::getSortOrder, BannerDO::getId))
                .stream().map(OperationPersistenceConverter::toBanner).toList();
    }

    @Override public List<Banner> findActiveBySlot(String slotCode) {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectList(Wrappers.lambdaQuery(BannerDO.class)
                .eq(BannerDO::getSlotCode, slotCode)
                .eq(BannerDO::getStatus, BannerStatus.ONLINE.name())
                .eq(BannerDO::getDeleted, false)
                .le(BannerDO::getStartAt, now).ge(BannerDO::getEndAt, now)
                .orderByAsc(BannerDO::getSortOrder, BannerDO::getId))
                .stream().map(OperationPersistenceConverter::toBanner).toList();
    }

    @Override public Banner save(Banner banner) {
        BannerDO row = OperationPersistenceConverter.toBannerDO(banner);
        mapper.insert(row);
        return Banner.builder()
                .id(row.getId()).slotCode(banner.getSlotCode()).title(banner.getTitle())
                .imageUrl(banner.getImageUrl()).linkTarget(banner.getLinkTarget())
                .sortOrder(banner.getSortOrder()).timeWindow(banner.getTimeWindow())
                .status(banner.getStatus()).extJson(banner.getExtJson()).deleted(banner.isDeleted())
                .build();
    }

    @Override public void update(Banner banner) { mapper.updateById(OperationPersistenceConverter.toBannerDO(banner)); }
    @Override public void deleteById(Long id) { mapper.deleteById(id); }
}
"""))

add_main("infrastructure/persistence/repository/AnnouncementRepositoryImpl.java", J("""
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.AnnouncementStatus;
import com.novaplay.module.operation.domain.model.Announcement;
import com.novaplay.module.operation.domain.repository.AnnouncementRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.AnnouncementDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.AnnouncementReadDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.AnnouncementMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.AnnouncementReadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class AnnouncementRepositoryImpl implements AnnouncementRepository {
    private final AnnouncementMapper mapper;
    private final AnnouncementReadMapper readMapper;

    @Override public Optional<Announcement> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toAnnouncement(mapper.selectById(id)));
    }

    @Override public List<Announcement> findPublished(String category, int offset, int limit) {
        var q = Wrappers.lambdaQuery(AnnouncementDO.class)
                .eq(AnnouncementDO::getStatus, AnnouncementStatus.PUBLISHED.name())
                .eq(AnnouncementDO::getDeleted, false)
                .orderByDesc(AnnouncementDO::getPinned, AnnouncementDO::getPinOrder, AnnouncementDO::getPublishedAt);
        if (category != null && !category.isBlank()) q.eq(AnnouncementDO::getCategory, category);
        q.last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(OperationPersistenceConverter::toAnnouncement).toList();
    }

    @Override public long countPublished(String category) {
        var q = Wrappers.lambdaQuery(AnnouncementDO.class)
                .eq(AnnouncementDO::getStatus, AnnouncementStatus.PUBLISHED.name())
                .eq(AnnouncementDO::getDeleted, false);
        if (category != null && !category.isBlank()) q.eq(AnnouncementDO::getCategory, category);
        return mapper.selectCount(q);
    }

    @Override public long countPinned(String category) {
        var q = Wrappers.lambdaQuery(AnnouncementDO.class)
                .eq(AnnouncementDO::getStatus, AnnouncementStatus.PUBLISHED.name())
                .eq(AnnouncementDO::getPinned, true).eq(AnnouncementDO::getDeleted, false);
        if (category != null && !category.isBlank()) q.eq(AnnouncementDO::getCategory, category);
        return mapper.selectCount(q);
    }

    @Override public Announcement save(Announcement announcement) {
        AnnouncementDO row = OperationPersistenceConverter.toAnnouncementDO(announcement);
        mapper.insert(row);
        return Announcement.builder().id(row.getId()).title(announcement.getTitle())
                .content(announcement.getContent()).category(announcement.getCategory())
                .status(announcement.getStatus()).pinned(announcement.isPinned())
                .pinOrder(announcement.getPinOrder()).publishedAt(announcement.getPublishedAt())
                .withdrawnAt(announcement.getWithdrawnAt()).readCount(announcement.getReadCount())
                .coverUrl(announcement.getCoverUrl()).extJson(announcement.getExtJson())
                .deleted(announcement.isDeleted()).build();
    }

    @Override public void update(Announcement announcement) {
        mapper.updateById(OperationPersistenceConverter.toAnnouncementDO(announcement));
    }

    @Override public boolean existsRead(Long announcementId, Long userId) {
        return readMapper.selectCount(Wrappers.lambdaQuery(AnnouncementReadDO.class)
                .eq(AnnouncementReadDO::getAnnouncementId, announcementId)
                .eq(AnnouncementReadDO::getUserId, userId)) > 0;
    }

    @Override public void saveRead(Long announcementId, Long userId) {
        AnnouncementReadDO row = new AnnouncementReadDO();
        row.setAnnouncementId(announcementId);
        row.setUserId(userId);
        row.setReadAt(LocalDateTime.now());
        readMapper.insert(row);
    }
}
"""))

add_main("infrastructure/persistence/repository/CampaignRepositoryImpl.java", J("""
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
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class CampaignRepositoryImpl implements CampaignRepository {
    private final CampaignMapper mapper;
    private final CampaignRuleMapper ruleMapper;
    private final PrizeMapper prizeMapper;

    private Campaign load(CampaignDO row) {
        if (row == null) return null;
        List<CampaignRuleDO> rules = ruleMapper.selectList(Wrappers.lambdaQuery(CampaignRuleDO.class)
                .eq(CampaignRuleDO::getCampaignId, row.getId()).eq(CampaignRuleDO::getDeleted, false));
        List<PrizeDO> prizes = prizeMapper.selectList(Wrappers.lambdaQuery(PrizeDO.class)
                .eq(PrizeDO::getCampaignId, row.getId()).eq(PrizeDO::getDeleted, false));
        return OperationPersistenceConverter.toCampaign(row, rules, prizes);
    }

    @Override public Optional<Campaign> findById(Long id) { return Optional.ofNullable(load(mapper.selectById(id))); }

    @Override public Optional<Campaign> findByCode(String campaignCode) {
        CampaignDO row = mapper.selectOne(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getCampaignCode, campaignCode).eq(CampaignDO::getDeleted, false));
        return Optional.ofNullable(load(row));
    }

    @Override public boolean existsByCode(String campaignCode) {
        return mapper.selectCount(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getCampaignCode, campaignCode).eq(CampaignDO::getDeleted, false)) > 0;
    }

    @Override public List<Campaign> findOnline(int offset, int limit) {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectList(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getStatus, CampaignStatus.ONLINE.name())
                .eq(CampaignDO::getDeleted, false)
                .le(CampaignDO::getStartAt, now).ge(CampaignDO::getEndAt, now)
                .orderByDesc(CampaignDO::getStartAt)
                .last("LIMIT " + offset + "," + limit))
                .stream().map(this::load).toList();
    }

    @Override public long countOnline() {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectCount(Wrappers.lambdaQuery(CampaignDO.class)
                .eq(CampaignDO::getStatus, CampaignStatus.ONLINE.name())
                .eq(CampaignDO::getDeleted, false)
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
"""))

add_main("infrastructure/persistence/repository/RecommendationSlotRepositoryImpl.java", J("""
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
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class RecommendationSlotRepositoryImpl implements RecommendationSlotRepository {
    private final RecommendSlotMapper slotMapper;
    private final RecommendItemMapper itemMapper;

    private RecommendationSlot load(RecommendSlotDO slot) {
        if (slot == null) return null;
        List<RecommendItemDO> items = itemMapper.selectList(Wrappers.lambdaQuery(RecommendItemDO.class)
                .eq(RecommendItemDO::getSlotId, slot.getId()).eq(RecommendItemDO::getDeleted, false)
                .orderByAsc(RecommendItemDO::getSortOrder));
        return OperationPersistenceConverter.toRecommendSlot(slot, items);
    }

    @Override public Optional<RecommendationSlot> findBySlotCode(String slotCode) {
        RecommendSlotDO slot = slotMapper.selectOne(Wrappers.lambdaQuery(RecommendSlotDO.class)
                .eq(RecommendSlotDO::getSlotCode, slotCode).eq(RecommendSlotDO::getDeleted, false));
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
        row.setDeleted(false);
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
        row.setDeleted(slot.isDeleted());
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
"""))

add_main("infrastructure/persistence/repository/HomeConfigurationRepositoryImpl.java", J("""
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.HomeConfigStatus;
import com.novaplay.module.operation.domain.model.HomeConfiguration;
import com.novaplay.module.operation.domain.repository.HomeConfigurationRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.HomeConfigurationDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.HomeModuleDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.HomeConfigurationMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.HomeModuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class HomeConfigurationRepositoryImpl implements HomeConfigurationRepository {
    private final HomeConfigurationMapper mapper;
    private final HomeModuleMapper moduleMapper;

    private HomeConfiguration load(HomeConfigurationDO row) {
        if (row == null) return null;
        List<HomeModuleDO> modules = moduleMapper.selectList(Wrappers.lambdaQuery(HomeModuleDO.class)
                .eq(HomeModuleDO::getConfigId, row.getId()).eq(HomeModuleDO::getDeleted, false)
                .orderByAsc(HomeModuleDO::getSortOrder));
        return OperationPersistenceConverter.toHomeConfig(row, modules);
    }

    @Override public Optional<HomeConfiguration> findPublishedByChannel(String channel) {
        HomeConfigurationDO row = mapper.selectOne(Wrappers.lambdaQuery(HomeConfigurationDO.class)
                .eq(HomeConfigurationDO::getChannel, channel)
                .eq(HomeConfigurationDO::getStatus, HomeConfigStatus.PUBLISHED.name())
                .eq(HomeConfigurationDO::getDeleted, false)
                .orderByDesc(HomeConfigurationDO::getPublishedAt).last("LIMIT 1"));
        return Optional.ofNullable(load(row));
    }

    @Override public Optional<HomeConfiguration> findById(Long id) {
        return Optional.ofNullable(load(mapper.selectById(id)));
    }

    @Override public HomeConfiguration save(HomeConfiguration config) {
        HomeConfigurationDO row = new HomeConfigurationDO();
        row.setChannel(config.getChannel());
        row.setConfigName(config.getConfigName());
        row.setStatus(config.getStatus().name());
        row.setTabConfigJson(config.getTabConfigJson());
        row.setFeedConfigJson(config.getFeedConfigJson());
        row.setDecorationJson(config.getDecorationJson());
        row.setPublishedAt(config.getPublishedAt());
        row.setExtJson(config.getExtJson());
        row.setDeleted(false);
        mapper.insert(row);
        saveModules(row.getId(), config);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(HomeConfiguration config) {
        HomeConfigurationDO row = new HomeConfigurationDO();
        row.setId(config.getId());
        row.setChannel(config.getChannel());
        row.setConfigName(config.getConfigName());
        row.setStatus(config.getStatus().name());
        row.setTabConfigJson(config.getTabConfigJson());
        row.setFeedConfigJson(config.getFeedConfigJson());
        row.setDecorationJson(config.getDecorationJson());
        row.setPublishedAt(config.getPublishedAt());
        row.setExtJson(config.getExtJson());
        row.setDeleted(config.isDeleted());
        mapper.updateById(row);
        moduleMapper.delete(Wrappers.lambdaQuery(HomeModuleDO.class).eq(HomeModuleDO::getConfigId, config.getId()));
        saveModules(config.getId(), config);
    }

    @Override public void unpublishChannel(String channel) {
        mapper.update(null, Wrappers.lambdaUpdate(HomeConfigurationDO.class)
                .eq(HomeConfigurationDO::getChannel, channel)
                .eq(HomeConfigurationDO::getStatus, HomeConfigStatus.PUBLISHED.name())
                .set(HomeConfigurationDO::getStatus, HomeConfigStatus.DRAFT.name()));
    }

    private void saveModules(Long configId, HomeConfiguration config) {
        if (config.getModules() == null) return;
        for (var m : config.getModules()) {
            HomeModuleDO d = new HomeModuleDO();
            d.setConfigId(configId);
            d.setModuleCode(m.getModuleCode());
            d.setModuleType(m.getModuleType());
            d.setTitle(m.getTitle());
            d.setSortOrder(m.getSortOrder());
            d.setVisible(m.isVisible());
            d.setModuleJson(m.getModuleJson());
            moduleMapper.insert(d);
        }
    }
}
"""))

add_main("infrastructure/persistence/repository/StartupPageRepositoryImpl.java", J("""
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.model.StartupPage;
import com.novaplay.module.operation.domain.repository.StartupPageRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.StartupPageDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.StartupPageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class StartupPageRepositoryImpl implements StartupPageRepository {
    private final StartupPageMapper mapper;

    @Override public List<StartupPage> findActiveByPlatform(String platform) {
        LocalDateTime now = LocalDateTime.now();
        return mapper.selectList(Wrappers.lambdaQuery(StartupPageDO.class)
                .eq(StartupPageDO::getPlatform, platform)
                .eq(StartupPageDO::getStatus, "ONLINE")
                .eq(StartupPageDO::getDeleted, false)
                .le(StartupPageDO::getStartAt, now).ge(StartupPageDO::getEndAt, now)
                .orderByAsc(StartupPageDO::getSortOrder))
                .stream().map(OperationPersistenceConverter::toStartupPage).toList();
    }

    @Override public Optional<StartupPage> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toStartupPage(mapper.selectById(id)));
    }

    @Override public StartupPage save(StartupPage page) {
        StartupPageDO row = toDO(page);
        mapper.insert(row);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(StartupPage page) { mapper.updateById(toDO(page)); }

    @Override public List<StartupPage> findAll() {
        return mapper.selectList(Wrappers.lambdaQuery(StartupPageDO.class)
                .eq(StartupPageDO::getDeleted, false))
                .stream().map(OperationPersistenceConverter::toStartupPage).toList();
    }

    private StartupPageDO toDO(StartupPage page) {
        StartupPageDO d = new StartupPageDO();
        d.setId(page.getId());
        d.setPlatform(page.getPlatform());
        d.setTitle(page.getTitle());
        d.setMediaUrl(page.getMediaUrl());
        d.setMediaType(page.getMediaType());
        d.setDisplaySeconds(page.getDisplaySeconds());
        d.setSkipSeconds(page.getSkipSeconds());
        if (page.getLinkTarget() != null) {
            d.setLinkType(page.getLinkTarget().getLinkType());
            d.setLinkValue(page.getLinkTarget().getLinkValue());
        }
        if (page.getTimeWindow() != null) {
            d.setStartAt(page.getTimeWindow().getStartAt());
            d.setEndAt(page.getTimeWindow().getEndAt());
        }
        d.setStatus(page.getStatus());
        d.setSortOrder(page.getSortOrder());
        d.setExtJson(page.getExtJson());
        d.setDeleted(page.isDeleted());
        return d;
    }
}
"""))

add_main("infrastructure/persistence/repository/SensitiveWordRepositoryImpl.java", J("""
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.SensitiveWordStatus;
import com.novaplay.module.operation.domain.model.SensitiveWord;
import com.novaplay.module.operation.domain.repository.SensitiveWordRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.SensitiveWordDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.SensitiveWordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class SensitiveWordRepositoryImpl implements SensitiveWordRepository {
    private final SensitiveWordMapper mapper;

    @Override public Optional<SensitiveWord> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toSensitiveWord(mapper.selectById(id)));
    }

    @Override public Optional<SensitiveWord> findByNormalized(String wordNormalized, String category) {
        SensitiveWordDO row = mapper.selectOne(Wrappers.lambdaQuery(SensitiveWordDO.class)
                .eq(SensitiveWordDO::getWordNormalized, wordNormalized)
                .eq(SensitiveWordDO::getCategory, category)
                .eq(SensitiveWordDO::getDeleted, false));
        return Optional.ofNullable(OperationPersistenceConverter.toSensitiveWord(row));
    }

    @Override public List<SensitiveWord> findEnabled() {
        return mapper.selectList(Wrappers.lambdaQuery(SensitiveWordDO.class)
                .eq(SensitiveWordDO::getStatus, SensitiveWordStatus.ENABLED.name())
                .eq(SensitiveWordDO::getDeleted, false))
                .stream().map(OperationPersistenceConverter::toSensitiveWord).toList();
    }

    @Override public SensitiveWord save(SensitiveWord word) {
        SensitiveWordDO row = toDO(word);
        mapper.insert(row);
        return SensitiveWord.builder().id(row.getId()).word(word.getWord())
                .wordNormalized(word.getWordNormalized()).category(word.getCategory())
                .level(word.getLevel()).status(word.getStatus()).source(word.getSource())
                .extJson(word.getExtJson()).deleted(word.isDeleted()).build();
    }

    @Override public void update(SensitiveWord word) { mapper.updateById(toDO(word)); }
    @Override public void deleteById(Long id) { mapper.deleteById(id); }

    @Override public void saveBatch(List<SensitiveWord> words) {
        for (SensitiveWord word : words) save(word);
    }

    private SensitiveWordDO toDO(SensitiveWord word) {
        SensitiveWordDO d = new SensitiveWordDO();
        d.setId(word.getId());
        d.setWord(word.getWord());
        d.setWordNormalized(word.getWordNormalized());
        d.setCategory(word.getCategory());
        d.setLevel(word.getLevel());
        d.setStatus(word.getStatus().name());
        d.setSource(word.getSource());
        d.setExtJson(word.getExtJson());
        d.setDeleted(word.isDeleted());
        return d;
    }
}
"""))

add_main("infrastructure/persistence/repository/AppVersionRepositoryImpl.java", J("""
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.AppVersionStatus;
import com.novaplay.module.operation.domain.model.AppVersion;
import com.novaplay.module.operation.domain.repository.AppVersionRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.AppVersionDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.AppVersionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
{P}
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class AppVersionRepositoryImpl implements AppVersionRepository {
    private final AppVersionMapper mapper;

    @Override public Optional<AppVersion> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toAppVersion(mapper.selectById(id)));
    }

    @Override public Optional<AppVersion> findLatestEffective(String platform) {
        AppVersionDO row = mapper.selectOne(Wrappers.lambdaQuery(AppVersionDO.class)
                .eq(AppVersionDO::getPlatform, platform)
                .in(AppVersionDO::getStatus, AppVersionStatus.GRAY.name(), AppVersionStatus.RELEASED.name())
                .eq(AppVersionDO::getDeleted, false)
                .orderByDesc(AppVersionDO::getVersionCode).last("LIMIT 1"));
        return Optional.ofNullable(OperationPersistenceConverter.toAppVersion(row));
    }

    @Override public boolean existsByPlatformAndCode(String platform, int versionCode) {
        return mapper.selectCount(Wrappers.lambdaQuery(AppVersionDO.class)
                .eq(AppVersionDO::getPlatform, platform)
                .eq(AppVersionDO::getVersionCode, versionCode)
                .eq(AppVersionDO::getDeleted, false)) > 0;
    }

    @Override public List<AppVersion> findByPlatform(String platform) {
        return mapper.selectList(Wrappers.lambdaQuery(AppVersionDO.class)
                .eq(AppVersionDO::getPlatform, platform).eq(AppVersionDO::getDeleted, false)
                .orderByDesc(AppVersionDO::getVersionCode))
                .stream().map(OperationPersistenceConverter::toAppVersion).toList();
    }

    @Override public AppVersion save(AppVersion version) {
        AppVersionDO row = toDO(version);
        mapper.insert(row);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(AppVersion version) { mapper.updateById(toDO(version)); }

    private AppVersionDO toDO(AppVersion v) {
        AppVersionDO d = new AppVersionDO();
        d.setId(v.getId());
        d.setPlatform(v.getPlatform());
        d.setVersionName(v.getVersionName());
        d.setVersionCode(v.getVersionCode());
        d.setReleaseChannel(v.getReleaseChannel());
        d.setStatus(v.getStatus().name());
        d.setForceUpdate(v.isForceUpdate());
        d.setMinSupportVersionCode(v.getMinSupportVersionCode());
        d.setDownloadUrl(v.getDownloadUrl());
        d.setGrayRatio(v.getGrayRatio());
        d.setReleaseNotes(v.getReleaseNotes());
        d.setPublishedAt(v.getPublishedAt());
        d.setExtJson(v.getExtJson());
        d.setDeleted(v.isDeleted());
        return d;
    }
}
"""))

add_main("infrastructure/persistence/repository/OutboxRepositoryImpl.java", J("""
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
{P}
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
"""))

exec(open(Path(__file__).with_name("_generate_operation_biz_rest3.py"), encoding="utf-8").read())
