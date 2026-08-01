# Continuation of generate_operation_biz.py

# ==================== REPOSITORY INTERFACES ====================
add_main("domain/repository/BannerRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.Banner;
import java.util.List;
import java.util.Optional;

public interface BannerRepository {
    Optional<Banner> findById(Long id);
    List<Banner> findBySlot(String slotCode);
    List<Banner> findActiveBySlot(String slotCode);
    Banner save(Banner banner);
    void update(Banner banner);
    void deleteById(Long id);
}
""")

add_main("domain/repository/AnnouncementRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.Announcement;
import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository {
    Optional<Announcement> findById(Long id);
    List<Announcement> findPublished(String category, int offset, int limit);
    long countPublished(String category);
    long countPinned(String category);
    Announcement save(Announcement announcement);
    void update(Announcement announcement);
    boolean existsRead(Long announcementId, Long userId);
    void saveRead(Long announcementId, Long userId);
}
""")

add_main("domain/repository/CampaignRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.Campaign;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository {
    Optional<Campaign> findById(Long id);
    Optional<Campaign> findByCode(String campaignCode);
    boolean existsByCode(String campaignCode);
    List<Campaign> findOnline(int offset, int limit);
    long countOnline();
    Campaign save(Campaign campaign);
    void update(Campaign campaign);
}
""")

add_main("domain/repository/RecommendationSlotRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.RecommendationSlot;
import java.util.Optional;

public interface RecommendationSlotRepository {
    Optional<RecommendationSlot> findBySlotCode(String slotCode);
    Optional<RecommendationSlot> findById(Long id);
    RecommendationSlot save(RecommendationSlot slot);
    void update(RecommendationSlot slot);
}
""")

add_main("domain/repository/HomeConfigurationRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.HomeConfiguration;
import java.util.Optional;

public interface HomeConfigurationRepository {
    Optional<HomeConfiguration> findPublishedByChannel(String channel);
    Optional<HomeConfiguration> findById(Long id);
    HomeConfiguration save(HomeConfiguration config);
    void update(HomeConfiguration config);
    void unpublishChannel(String channel);
}
""")

add_main("domain/repository/StartupPageRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.StartupPage;
import java.util.List;
import java.util.Optional;

public interface StartupPageRepository {
    List<StartupPage> findActiveByPlatform(String platform);
    Optional<StartupPage> findById(Long id);
    StartupPage save(StartupPage page);
    void update(StartupPage page);
    List<StartupPage> findAll();
}
""")

add_main("domain/repository/SensitiveWordRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.SensitiveWord;
import java.util.List;
import java.util.Optional;

public interface SensitiveWordRepository {
    Optional<SensitiveWord> findById(Long id);
    Optional<SensitiveWord> findByNormalized(String wordNormalized, String category);
    List<SensitiveWord> findEnabled();
    SensitiveWord save(SensitiveWord word);
    void update(SensitiveWord word);
    void deleteById(Long id);
    void saveBatch(List<SensitiveWord> words);
}
""")

add_main("domain/repository/AppVersionRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.AppVersion;
import java.util.List;
import java.util.Optional;

public interface AppVersionRepository {
    Optional<AppVersion> findById(Long id);
    Optional<AppVersion> findLatestEffective(String platform);
    boolean existsByPlatformAndCode(String platform, int versionCode);
    List<AppVersion> findByPlatform(String platform);
    AppVersion save(AppVersion version);
    void update(AppVersion version);
}
""")

add_main("domain/repository/OutboxRepository.java", """
package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.OperationOutboxEvent;
import java.time.LocalDateTime;
import java.util.List;

public interface OutboxRepository {
    OperationOutboxEvent save(OperationOutboxEvent event);
    void update(OperationOutboxEvent event);
    List<OperationOutboxEvent> findPending(LocalDateTime before, int limit);
}
""")

add_main("domain/gateway/OperationCacheGateway.java", """
package com.novaplay.module.operation.domain.gateway;

import com.novaplay.module.operation.domain.model.*;
import java.util.List;
import java.util.Optional;

public interface OperationCacheGateway {
    void evictBanner(String slotCode);
    Optional<List<Banner>> getBanners(String slotCode);
    void putBanners(String slotCode, List<Banner> banners);

    void evictAnnouncement(String scope);
    Optional<List<Announcement>> getAnnouncements(String scope);
    void putAnnouncements(String scope, List<Announcement> announcements);

    void evictCampaign(String campaignCode);
    Optional<Campaign> getCampaign(String campaignCode);
    void putCampaign(String campaignCode, Campaign campaign);
    void evictCampaignList(String status);
    Optional<List<Campaign>> getCampaignList(String status);
    void putCampaignList(String status, List<Campaign> campaigns);

    void evictRecommend(String slotCode);
    Optional<RecommendationSlot> getRecommendSlot(String slotCode);
    void putRecommendSlot(String slotCode, RecommendationSlot slot);

    void evictHome(String channel);
    Optional<HomeConfiguration> getHome(String channel);
    void putHome(String channel, HomeConfiguration config);

    void evictStartup(String platform);
    Optional<List<StartupPage>> getStartup(String platform);
    void putStartup(String platform, List<StartupPage> pages);

    void evictVersion(String platform);
    Optional<AppVersion> getVersion(String platform);
    void putVersion(String platform, AppVersion version);

    void evictSensitiveDict();
    Optional<List<SensitiveWord>> getSensitiveDict();
    void putSensitiveDict(List<SensitiveWord> words);

    boolean tryMarkMqProcessed(String eventId);
}
""")

# ==================== PERSISTENCE DO + MAPPER ====================
TABLES = [
    ("BannerDO", "ops_banner", [
        ("String", "slotCode"), ("String", "title"), ("String", "imageUrl"),
        ("String", "linkType"), ("String", "linkValue"), ("Integer", "sortOrder"),
        ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"),
        ("String", "status"), ("String", "extJson"),
    ]),
    ("AnnouncementDO", "ops_announcement", [
        ("String", "title"), ("String", "content"), ("String", "category"), ("String", "status"),
        ("Boolean", "pinned"), ("Integer", "pinOrder"),
        ("java.time.LocalDateTime", "publishedAt"), ("java.time.LocalDateTime", "withdrawnAt"),
        ("Long", "readCount"), ("String", "coverUrl"), ("String", "extJson"),
    ]),
    ("AnnouncementReadDO", "ops_announcement_read", [
        ("Long", "announcementId"), ("Long", "userId"),
        ("java.time.LocalDateTime", "readAt"),
    ]),
    ("CampaignDO", "ops_campaign", [
        ("String", "campaignCode"), ("String", "title"), ("String", "description"),
        ("String", "campaignType"), ("String", "coverUrl"),
        ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"),
        ("String", "status"), ("Long", "participantCount"), ("String", "ruleSummary"), ("String", "extJson"),
    ]),
    ("CampaignRuleDO", "ops_campaign_rule", [
        ("Long", "campaignId"), ("String", "ruleCode"), ("String", "ruleType"),
        ("String", "ruleExprJson"), ("Integer", "sortOrder"), ("String", "status"),
    ]),
    ("CampaignParticipantDO", "ops_campaign_participant", [
        ("Long", "campaignId"), ("Long", "userId"), ("String", "joinSource"),
        ("java.time.LocalDateTime", "joinAt"), ("String", "status"), ("String", "rewardRef"), ("String", "extJson"),
    ]),
    ("PrizeDO", "ops_prize", [
        ("Long", "campaignId"), ("String", "prizeCode"), ("String", "prizeName"),
        ("String", "prizeType"), ("String", "prizeValueJson"), ("Integer", "sortOrder"), ("String", "status"),
    ]),
    ("PrizeStockDO", "ops_prize_stock", [
        ("Long", "prizeId"), ("Integer", "totalStock"), ("Integer", "remainStock"), ("Integer", "lockedStock"),
    ]),
    ("RecommendSlotDO", "ops_recommend_slot", [
        ("String", "slotCode"), ("String", "slotName"), ("String", "status"),
        ("String", "description"), ("String", "extJson"),
    ]),
    ("RecommendItemDO", "ops_recommend_item", [
        ("Long", "slotId"), ("String", "targetType"), ("Long", "targetId"),
        ("String", "title"), ("String", "coverUrl"), ("Integer", "sortOrder"),
        ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"),
        ("String", "status"), ("String", "extJson"),
    ]),
    ("HomeConfigurationDO", "ops_home_configuration", [
        ("String", "channel"), ("String", "configName"), ("String", "status"),
        ("String", "tabConfigJson"), ("String", "feedConfigJson"), ("String", "decorationJson"),
        ("java.time.LocalDateTime", "publishedAt"), ("String", "extJson"),
    ]),
    ("HomeModuleDO", "ops_home_module", [
        ("Long", "configId"), ("String", "moduleCode"), ("String", "moduleType"),
        ("String", "title"), ("Integer", "sortOrder"), ("Boolean", "visible"), ("String", "moduleJson"),
    ]),
    ("StartupPageDO", "ops_startup_page", [
        ("String", "platform"), ("String", "title"), ("String", "mediaUrl"), ("String", "mediaType"),
        ("Integer", "displaySeconds"), ("Integer", "skipSeconds"),
        ("String", "linkType"), ("String", "linkValue"),
        ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"),
        ("String", "status"), ("Integer", "sortOrder"), ("String", "extJson"),
    ]),
    ("SensitiveWordDO", "ops_sensitive_word", [
        ("String", "word"), ("String", "wordNormalized"), ("String", "category"),
        ("String", "level"), ("String", "status"), ("String", "source"), ("String", "extJson"),
    ]),
    ("AppVersionDO", "ops_app_version", [
        ("String", "platform"), ("String", "versionName"), ("Integer", "versionCode"),
        ("String", "releaseChannel"), ("String", "status"), ("Boolean", "forceUpdate"),
        ("Integer", "minSupportVersionCode"), ("String", "downloadUrl"), ("Integer", "grayRatio"),
        ("String", "releaseNotes"), ("java.time.LocalDateTime", "publishedAt"), ("String", "extJson"),
    ]),
    ("OperationOutboxEventDO", "ops_outbox_event", [
        ("String", "eventId"), ("String", "eventType"), ("String", "routingKey"),
        ("String", "payloadJson"), ("String", "status"), ("Integer", "retryCount"),
        ("java.time.LocalDateTime", "nextRetryAt"), ("java.time.LocalDateTime", "sentAt"),
        ("String", "errorMessage"),
    ]),
]

for cls, table, fields in TABLES:
    field_lines = "\n".join(f"    private {t} {n};" for t, n in fields)
    add_main(f"infrastructure/persistence/dataobject/{cls}.java", f"""
package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("{table}")
public class {cls} extends BaseEntity {{
{field_lines}
}}
""")
    mapper = cls.replace("DO", "Mapper")
    add_main(f"infrastructure/persistence/mapper/{mapper}.java", f"""
package com.novaplay.module.operation.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.{cls};
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface {mapper} extends BaseMapper<{cls}> {{
}}
""")

# ==================== CONVERTER (simplified) ====================
add_main("infrastructure/converter/OperationPersistenceConverter.java", """
package com.novaplay.module.operation.infrastructure.converter;

import com.novaplay.module.operation.domain.enums.*;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.model.vo.*;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.*;
import java.util.List;
import java.util.stream.Collectors;

public final class OperationPersistenceConverter {
    private OperationPersistenceConverter() {}

    public static Banner toBanner(BannerDO d) {
        if (d == null) return null;
        return Banner.builder()
                .id(d.getId()).slotCode(d.getSlotCode()).title(d.getTitle()).imageUrl(d.getImageUrl())
                .linkTarget(LinkTarget.of(d.getLinkType(), d.getLinkValue()))
                .sortOrder(SortOrder.of(d.getSortOrder()))
                .timeWindow(TimeWindow.of(d.getStartAt(), d.getEndAt()))
                .status(BannerStatus.from(d.getStatus()))
                .extJson(d.getExtJson())
                .deleted(Boolean.TRUE.equals(d.getDeleted()))
                .build();
    }

    public static BannerDO toBannerDO(Banner b) {
        BannerDO d = new BannerDO();
        d.setId(b.getId());
        d.setSlotCode(b.getSlotCode());
        d.setTitle(b.getTitle());
        d.setImageUrl(b.getImageUrl());
        if (b.getLinkTarget() != null) {
            d.setLinkType(b.getLinkTarget().getLinkType());
            d.setLinkValue(b.getLinkTarget().getLinkValue());
        }
        d.setSortOrder(b.getSortOrder() == null ? 0 : b.getSortOrder().getValue());
        if (b.getTimeWindow() != null) {
            d.setStartAt(b.getTimeWindow().getStartAt());
            d.setEndAt(b.getTimeWindow().getEndAt());
        }
        d.setStatus(b.getStatus() == null ? null : b.getStatus().name());
        d.setExtJson(b.getExtJson());
        d.setDeleted(b.isDeleted());
        return d;
    }

    public static Announcement toAnnouncement(AnnouncementDO d) {
        if (d == null) return null;
        return Announcement.builder()
                .id(d.getId()).title(d.getTitle()).content(d.getContent()).category(d.getCategory())
                .status(AnnouncementStatus.from(d.getStatus()))
                .pinned(Boolean.TRUE.equals(d.getPinned())).pinOrder(d.getPinOrder() == null ? 0 : d.getPinOrder())
                .publishedAt(d.getPublishedAt()).withdrawnAt(d.getWithdrawnAt())
                .readCount(d.getReadCount() == null ? 0L : d.getReadCount())
                .coverUrl(d.getCoverUrl()).extJson(d.getExtJson())
                .deleted(Boolean.TRUE.equals(d.getDeleted()))
                .build();
    }

    public static AnnouncementDO toAnnouncementDO(Announcement a) {
        AnnouncementDO d = new AnnouncementDO();
        d.setId(a.getId());
        d.setTitle(a.getTitle());
        d.setContent(a.getContent());
        d.setCategory(a.getCategory());
        d.setStatus(a.getStatus() == null ? null : a.getStatus().name());
        d.setPinned(a.isPinned());
        d.setPinOrder(a.getPinOrder());
        d.setPublishedAt(a.getPublishedAt());
        d.setWithdrawnAt(a.getWithdrawnAt());
        d.setReadCount(a.getReadCount());
        d.setCoverUrl(a.getCoverUrl());
        d.setExtJson(a.getExtJson());
        d.setDeleted(a.isDeleted());
        return d;
    }

    public static Campaign toCampaign(CampaignDO d, List<CampaignRuleDO> rules, List<PrizeDO> prizes) {
        if (d == null) return null;
        Campaign.CampaignBuilder builder = Campaign.builder()
                .id(d.getId()).campaignCode(d.getCampaignCode()).title(d.getTitle())
                .description(d.getDescription()).campaignType(CampaignType.from(d.getCampaignType()))
                .coverUrl(d.getCoverUrl())
                .timeWindow(TimeWindow.of(d.getStartAt(), d.getEndAt()))
                .status(CampaignStatus.from(d.getStatus()))
                .participantCount(d.getParticipantCount() == null ? 0L : d.getParticipantCount())
                .ruleSummary(d.getRuleSummary()).extJson(d.getExtJson())
                .deleted(Boolean.TRUE.equals(d.getDeleted()));
        if (rules != null) {
            builder.rules(rules.stream().map(OperationPersistenceConverter::toCampaignRule).collect(Collectors.toList()));
        }
        if (prizes != null) {
            builder.prizes(prizes.stream().map(OperationPersistenceConverter::toPrize).collect(Collectors.toList()));
        }
        return builder.build();
    }

    public static CampaignDO toCampaignDO(Campaign c) {
        CampaignDO d = new CampaignDO();
        d.setId(c.getId());
        d.setCampaignCode(c.getCampaignCode());
        d.setTitle(c.getTitle());
        d.setDescription(c.getDescription());
        d.setCampaignType(c.getCampaignType() == null ? null : c.getCampaignType().name());
        d.setCoverUrl(c.getCoverUrl());
        if (c.getTimeWindow() != null) {
            d.setStartAt(c.getTimeWindow().getStartAt());
            d.setEndAt(c.getTimeWindow().getEndAt());
        }
        d.setStatus(c.getStatus() == null ? null : c.getStatus().name());
        d.setParticipantCount(c.getParticipantCount());
        d.setRuleSummary(c.getRuleSummary());
        d.setExtJson(c.getExtJson());
        d.setDeleted(c.isDeleted());
        return d;
    }

    public static CampaignRule toCampaignRule(CampaignRuleDO d) {
        return CampaignRule.builder()
                .id(d.getId()).campaignId(d.getCampaignId()).ruleCode(d.getRuleCode())
                .ruleType(d.getRuleType()).ruleExprJson(d.getRuleExprJson())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .status(d.getStatus()).build();
    }

    public static Prize toPrize(PrizeDO d) {
        return Prize.builder()
                .id(d.getId()).campaignId(d.getCampaignId()).prizeCode(d.getPrizeCode())
                .prizeName(d.getPrizeName()).prizeType(d.getPrizeType())
                .prizeValueJson(d.getPrizeValueJson())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .status(d.getStatus()).build();
    }

    public static RecommendationSlot toRecommendSlot(RecommendSlotDO slot, List<RecommendItemDO> items) {
        if (slot == null) return null;
        RecommendationSlot.RecommendationSlotBuilder b = RecommendationSlot.builder()
                .id(slot.getId()).slotCode(slot.getSlotCode()).slotName(slot.getSlotName())
                .status(RecommendSlotStatus.valueOf(slot.getStatus()))
                .description(slot.getDescription()).extJson(slot.getExtJson())
                .deleted(Boolean.TRUE.equals(slot.getDeleted()));
        if (items != null) {
            b.items(items.stream().map(OperationPersistenceConverter::toRecommendItem).collect(Collectors.toList()));
        }
        return b.build();
    }

    public static RecommendItem toRecommendItem(RecommendItemDO d) {
        TimeWindow tw = null;
        if (d.getStartAt() != null && d.getEndAt() != null) {
            tw = TimeWindow.of(d.getStartAt(), d.getEndAt());
        }
        return RecommendItem.builder()
                .id(d.getId()).slotId(d.getSlotId())
                .targetRef(TargetRef.builder().targetType(d.getTargetType()).targetId(d.getTargetId()).build())
                .title(d.getTitle()).coverUrl(d.getCoverUrl())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .timeWindow(tw).status(d.getStatus()).extJson(d.getExtJson())
                .build();
    }

    public static HomeConfiguration toHomeConfig(HomeConfigurationDO d, List<HomeModuleDO> modules) {
        if (d == null) return null;
        HomeConfiguration.HomeConfigurationBuilder b = HomeConfiguration.builder()
                .id(d.getId()).channel(d.getChannel()).configName(d.getConfigName())
                .status(HomeConfigStatus.valueOf(d.getStatus()))
                .tabConfigJson(d.getTabConfigJson()).feedConfigJson(d.getFeedConfigJson())
                .decorationJson(d.getDecorationJson()).publishedAt(d.getPublishedAt())
                .extJson(d.getExtJson()).deleted(Boolean.TRUE.equals(d.getDeleted()));
        if (modules != null) {
            b.modules(modules.stream().map(m -> HomeModule.builder()
                    .id(m.getId()).configId(m.getConfigId()).moduleCode(m.getModuleCode())
                    .moduleType(m.getModuleType()).title(m.getTitle())
                    .sortOrder(m.getSortOrder() == null ? 0 : m.getSortOrder())
                    .visible(Boolean.TRUE.equals(m.getVisible())).moduleJson(m.getModuleJson())
                    .build()).collect(Collectors.toList()));
        }
        return b.build();
    }

    public static StartupPage toStartupPage(StartupPageDO d) {
        if (d == null) return null;
        return StartupPage.builder()
                .id(d.getId()).platform(d.getPlatform()).title(d.getTitle())
                .mediaUrl(d.getMediaUrl()).mediaType(d.getMediaType())
                .displaySeconds(d.getDisplaySeconds() == null ? 3 : d.getDisplaySeconds())
                .skipSeconds(d.getSkipSeconds() == null ? 3 : d.getSkipSeconds())
                .linkTarget(LinkTarget.of(d.getLinkType(), d.getLinkValue()))
                .timeWindow(TimeWindow.of(d.getStartAt(), d.getEndAt()))
                .status(d.getStatus()).sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .extJson(d.getExtJson()).deleted(Boolean.TRUE.equals(d.getDeleted()))
                .build();
    }

    public static SensitiveWord toSensitiveWord(SensitiveWordDO d) {
        if (d == null) return null;
        return SensitiveWord.builder()
                .id(d.getId()).word(d.getWord()).wordNormalized(d.getWordNormalized())
                .category(d.getCategory()).level(d.getLevel())
                .status(SensitiveWordStatus.valueOf(d.getStatus()))
                .source(d.getSource()).extJson(d.getExtJson())
                .deleted(Boolean.TRUE.equals(d.getDeleted()))
                .build();
    }

    public static AppVersion toAppVersion(AppVersionDO d) {
        if (d == null) return null;
        return AppVersion.builder()
                .id(d.getId()).platform(d.getPlatform()).versionName(d.getVersionName())
                .versionCode(d.getVersionCode() == null ? 0 : d.getVersionCode())
                .releaseChannel(d.getReleaseChannel())
                .status(AppVersionStatus.valueOf(d.getStatus()))
                .forceUpdate(Boolean.TRUE.equals(d.getForceUpdate()))
                .minSupportVersionCode(d.getMinSupportVersionCode())
                .downloadUrl(d.getDownloadUrl())
                .grayRatio(d.getGrayRatio() == null ? 0 : d.getGrayRatio())
                .releaseNotes(d.getReleaseNotes()).publishedAt(d.getPublishedAt())
                .extJson(d.getExtJson()).deleted(Boolean.TRUE.equals(d.getDeleted()))
                .build();
    }

    public static OperationOutboxEvent toOutbox(OperationOutboxEventDO d) {
        return OperationOutboxEvent.builder()
                .id(d.getId()).eventId(d.getEventId()).eventType(d.getEventType())
                .routingKey(d.getRoutingKey()).payloadJson(d.getPayloadJson())
                .status(OutboxStatus.valueOf(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt()).sentAt(d.getSentAt())
                .errorMessage(d.getErrorMessage()).build();
    }

    public static OperationOutboxEventDO toOutboxDO(OperationOutboxEvent e) {
        OperationOutboxEventDO d = new OperationOutboxEventDO();
        d.setId(e.getId());
        d.setEventId(e.getEventId());
        d.setEventType(e.getEventType());
        d.setRoutingKey(e.getRoutingKey());
        d.setPayloadJson(e.getPayloadJson());
        d.setStatus(e.getStatus() == null ? null : e.getStatus().name());
        d.setRetryCount(e.getRetryCount());
        d.setNextRetryAt(e.getNextRetryAt());
        d.setSentAt(e.getSentAt());
        d.setErrorMessage(e.getErrorMessage());
        return d;
    }
}
""")

exec(open(Path(__file__).with_name("_generate_operation_biz_rest2.py"), encoding="utf-8").read())
