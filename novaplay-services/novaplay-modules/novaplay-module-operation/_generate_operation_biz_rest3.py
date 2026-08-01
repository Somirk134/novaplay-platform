# Continuation part 3 - services, cache, mq, controllers, config, tests, pom

add_main("application/support/OperationCacheKeys.java", """
package com.novaplay.module.operation.application.support;

import java.time.Duration;

public final class OperationCacheKeys {
    private OperationCacheKeys() {}

    public static final Duration BANNER_TTL = Duration.ofMinutes(5);
    public static final Duration ANNOUNCEMENT_TTL = Duration.ofMinutes(5);
    public static final Duration CAMPAIGN_TTL = Duration.ofMinutes(5);
    public static final Duration RECOMMEND_TTL = Duration.ofMinutes(5);
    public static final Duration HOME_TTL = Duration.ofMinutes(10);
    public static final Duration STARTUP_TTL = Duration.ofMinutes(10);
    public static final Duration VERSION_TTL = Duration.ofMinutes(10);
    public static final Duration SENSITIVE_TTL = Duration.ofMinutes(30);
    public static final Duration MQ_IDEMPOTENT_TTL = Duration.ofHours(24);

    public static String banner(String slot) { return "ops:banner:" + slot; }
    public static String announcement(String scope) { return "ops:announcement:" + scope; }
    public static String campaign(String code) { return "ops:campaign:" + code; }
    public static String campaignList(String status) { return "ops:campaign:list:" + status; }
    public static String recommend(String slotCode) { return "ops:recommend:" + slotCode; }
    public static String home(String channel) { return "ops:home:" + channel; }
    public static String startup(String platform) { return "ops:startup:" + platform; }
    public static String version(String platform) { return "ops:version:" + platform; }
    public static String sensitiveDict() { return "ops:sensitive:dict"; }
    public static String mqIdempotent(String eventId) { return "ops:mq:idempotent:" + eventId; }
}
""")

add_main("infrastructure/cache/OperationCacheGatewayImpl.java", J("""
package com.novaplay.module.operation.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.operation.application.support.OperationCacheKeys;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
{P}
@RequiredArgsConstructor
public class OperationCacheGatewayImpl implements OperationCacheGateway {
    private final CacheService cacheService;

    @Override public void evictBanner(String slotCode) { cacheService.delete(OperationCacheKeys.banner(slotCode)); }
    @Override public Optional<List<Banner>> getBanners(String slotCode) {
        return cacheService.get(OperationCacheKeys.banner(slotCode), List.class).map(v -> (List<Banner>) v);
    }
    @Override public void putBanners(String slotCode, List<Banner> banners) {
        cacheService.set(OperationCacheKeys.banner(slotCode), banners, OperationCacheKeys.BANNER_TTL);
    }

    @Override public void evictAnnouncement(String scope) { cacheService.delete(OperationCacheKeys.announcement(scope)); }
    @Override public Optional<List<Announcement>> getAnnouncements(String scope) {
        return cacheService.get(OperationCacheKeys.announcement(scope), List.class).map(v -> (List<Announcement>) v);
    }
    @Override public void putAnnouncements(String scope, List<Announcement> announcements) {
        cacheService.set(OperationCacheKeys.announcement(scope), announcements, OperationCacheKeys.ANNOUNCEMENT_TTL);
    }

    @Override public void evictCampaign(String campaignCode) { cacheService.delete(OperationCacheKeys.campaign(campaignCode)); }
    @Override public Optional<Campaign> getCampaign(String campaignCode) {
        return cacheService.get(OperationCacheKeys.campaign(campaignCode), Campaign.class);
    }
    @Override public void putCampaign(String campaignCode, Campaign campaign) {
        cacheService.set(OperationCacheKeys.campaign(campaignCode), campaign, OperationCacheKeys.CAMPAIGN_TTL);
    }
    @Override public void evictCampaignList(String status) { cacheService.delete(OperationCacheKeys.campaignList(status)); }
    @Override public Optional<List<Campaign>> getCampaignList(String status) {
        return cacheService.get(OperationCacheKeys.campaignList(status), List.class).map(v -> (List<Campaign>) v);
    }
    @Override public void putCampaignList(String status, List<Campaign> campaigns) {
        cacheService.set(OperationCacheKeys.campaignList(status), campaigns, OperationCacheKeys.CAMPAIGN_TTL);
    }

    @Override public void evictRecommend(String slotCode) { cacheService.delete(OperationCacheKeys.recommend(slotCode)); }
    @Override public Optional<RecommendationSlot> getRecommendSlot(String slotCode) {
        return cacheService.get(OperationCacheKeys.recommend(slotCode), RecommendationSlot.class);
    }
    @Override public void putRecommendSlot(String slotCode, RecommendationSlot slot) {
        cacheService.set(OperationCacheKeys.recommend(slotCode), slot, OperationCacheKeys.RECOMMEND_TTL);
    }

    @Override public void evictHome(String channel) { cacheService.delete(OperationCacheKeys.home(channel)); }
    @Override public Optional<HomeConfiguration> getHome(String channel) {
        return cacheService.get(OperationCacheKeys.home(channel), HomeConfiguration.class);
    }
    @Override public void putHome(String channel, HomeConfiguration config) {
        cacheService.set(OperationCacheKeys.home(channel), config, OperationCacheKeys.HOME_TTL);
    }

    @Override public void evictStartup(String platform) { cacheService.delete(OperationCacheKeys.startup(platform)); }
    @Override public Optional<List<StartupPage>> getStartup(String platform) {
        return cacheService.get(OperationCacheKeys.startup(platform), List.class).map(v -> (List<StartupPage>) v);
    }
    @Override public void putStartup(String platform, List<StartupPage> pages) {
        cacheService.set(OperationCacheKeys.startup(platform), pages, OperationCacheKeys.STARTUP_TTL);
    }

    @Override public void evictVersion(String platform) { cacheService.delete(OperationCacheKeys.version(platform)); }
    @Override public Optional<AppVersion> getVersion(String platform) {
        return cacheService.get(OperationCacheKeys.version(platform), AppVersion.class);
    }
    @Override public void putVersion(String platform, AppVersion version) {
        cacheService.set(OperationCacheKeys.version(platform), version, OperationCacheKeys.VERSION_TTL);
    }

    @Override public void evictSensitiveDict() { cacheService.delete(OperationCacheKeys.sensitiveDict()); }
    @Override public Optional<List<SensitiveWord>> getSensitiveDict() {
        return cacheService.get(OperationCacheKeys.sensitiveDict(), List.class).map(v -> (List<SensitiveWord>) v);
    }
    @Override public void putSensitiveDict(List<SensitiveWord> words) {
        cacheService.set(OperationCacheKeys.sensitiveDict(), words, OperationCacheKeys.SENSITIVE_TTL);
    }

    @Override public boolean tryMarkMqProcessed(String eventId) {
        String key = OperationCacheKeys.mqIdempotent(eventId);
        if (cacheService.exists(key)) {
            return false;
        }
        cacheService.set(key, "1", OperationCacheKeys.MQ_IDEMPOTENT_TTL);
        return true;
    }
}
"""))

add_main("infrastructure/support/OperationMqConstants.java", """
package com.novaplay.module.operation.infrastructure.support;

public final class OperationMqConstants {
    private OperationMqConstants() {}
    public static final String OPERATION_EXCHANGE = "novaplay.operation.exchange";
    public static final String INBOUND_QUEUE = "novaplay.operation.inbound.queue";
}
""")

add_main("infrastructure/mq/OutboxRelay.java", J("""
package com.novaplay.module.operation.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.operation.domain.model.OperationOutboxEvent;
import com.novaplay.module.operation.infrastructure.support.OperationMqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Slf4j
@Component
{P}
@RequiredArgsConstructor
public class OutboxRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    public boolean relay(OperationOutboxEvent event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip outbox relay");
            return false;
        }
        try {
            publisher.publish(OperationMqConstants.OPERATION_EXCHANGE, event.getRoutingKey(),
                    EventEnvelope.of(event.getEventType(), event.getPayloadJson()));
            event.markSent(LocalDateTime.now());
            return true;
        } catch (Exception ex) {
            log.error("Failed to relay outbox event {}", event.getEventId(), ex);
            event.markFailed(ex.getMessage(), LocalDateTime.now().plusSeconds(30));
            return false;
        }
    }
}
"""))

add_main("infrastructure/mq/OutboxScheduler.java", J("""
package com.novaplay.module.operation.infrastructure.mq;

import com.novaplay.module.operation.domain.model.OperationOutboxEvent;
import com.novaplay.module.operation.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
{P}
@RequiredArgsConstructor
public class OutboxScheduler {
    private final OutboxRepository outboxRepository;
    private final OutboxRelay outboxRelay;

    @Scheduled(fixedDelayString = "${operation.outbox.poll-interval-ms:5000}")
    public void poll() {
        List<OperationOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (OperationOutboxEvent event : pending) {
            outboxRelay.relay(event);
            outboxRepository.update(event);
        }
    }
}
"""))

add_main("infrastructure/mq/OperationInboundConsumer.java", J("""
package com.novaplay.module.operation.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.operation.application.service.OperationInboundApplicationService;
import com.novaplay.module.operation.infrastructure.support.OperationMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("operationInboundConsumer")
{P}
public class OperationInboundConsumer extends AbstractEventConsumer<OperationInboundConsumer.Payload> {
    public static final String QUEUE = OperationMqConstants.INBOUND_QUEUE;

    private final OperationInboundApplicationService inboundService;

    public OperationInboundConsumer(OperationInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) {
            log.warn("OperationInboundConsumer received empty payload, eventId={}", envelope.getEventId());
            return;
        }
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), envelope.getPayload());
    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long userId;
        private Long campaignId;
        private String campaignCode;
        private Long reviewId;
        private String keyword;
        private Long paymentId;
    }
}
"""))

add_main("application/service/OutboxApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.operation.domain.enums.OutboxStatus;
import com.novaplay.module.operation.domain.model.OperationOutboxEvent;
import com.novaplay.module.operation.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
{P}
@RequiredArgsConstructor
public class OutboxApplicationService {
    private final OutboxRepository outboxRepository;

    @Transactional(rollbackFor = Exception.class)
    public void enqueue(String eventType, String routingKey, Map<String, Object> payload) {
        OperationOutboxEvent event = OperationOutboxEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .routingKey(routingKey)
                .payloadJson(JSONUtil.toJsonStr(payload))
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(LocalDateTime.now())
                .build();
        outboxRepository.save(event);
    }
}
"""))

add_main("application/service/OperationInboundApplicationService.java", J("""
package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.repository.CampaignRepository;
import com.novaplay.module.operation.infrastructure.mq.OperationInboundConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Slf4j
@Service
{P}
@RequiredArgsConstructor
public class OperationInboundApplicationService {
    private final OperationCacheGateway cacheGateway;
    private final CampaignRepository campaignRepository;
    private final CampaignApplicationService campaignApplicationService;

    @Transactional(rollbackFor = Exception.class)
    public void handleInbound(String eventType, String eventId, OperationInboundConsumer.Payload payload) {
        if (!cacheGateway.tryMarkMqProcessed(eventId)) {
            log.debug("Skip duplicate inbound event {}", eventId);
            return;
        }
        if (eventType == null) return;
        switch (eventType) {
            case "order.completed" -> handleOrderCompleted(payload);
            case "payment.success" -> handlePaymentSuccess(payload);
            case "governance.review.approved" -> log.info("Review approved projection, reviewId={}", payload.getReviewId());
            case "search.hot.updated" -> log.info("Hot keyword projection, keyword={}", payload.getKeyword());
            default -> log.debug("Unhandled inbound event type: {}", eventType);
        }
    }

    private void handleOrderCompleted(OperationInboundConsumer.Payload payload) {
        if (payload.getCampaignId() != null && payload.getUserId() != null) {
            campaignApplicationService.recordParticipation(payload.getCampaignId(), payload.getUserId(), "ORDER", LocalDateTime.now());
        }
    }

    private void handlePaymentSuccess(OperationInboundConsumer.Payload payload) {
        if (payload.getCampaignId() != null && payload.getUserId() != null) {
            campaignApplicationService.recordParticipation(payload.getCampaignId(), payload.getUserId(), "PAYMENT", LocalDateTime.now());
        }
    }
}
"""))

# Domain services
for svc in [
    ("BannerDomainService", "BannerRepository", "Banner", "bannerRepository", """
    public Banner require(Long id) {
        return bannerRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.BANNER_NOT_FOUND));
    }
    """),
    ("AnnouncementDomainService", "AnnouncementRepository", "Announcement", "announcementRepository", """
    public Announcement require(Long id) {
        return announcementRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.ANNOUNCEMENT_NOT_FOUND));
    }
    public void assertPinLimit(String category, int max) {
        if (announcementRepository.countPinned(category) >= max) {
            throw new BusinessException(OperationErrorCode.PIN_LIMIT_EXCEEDED);
        }
    }
    """),
    ("CampaignDomainService", "CampaignRepository", "Campaign", "campaignRepository", """
    public Campaign require(Long id) {
        return campaignRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.CAMPAIGN_NOT_FOUND));
    }
    public Campaign requireByCode(String code) {
        return campaignRepository.findByCode(code).orElseThrow(() -> new BusinessException(OperationErrorCode.CAMPAIGN_NOT_FOUND));
    }
    """),
    ("RecommendationSlotDomainService", "RecommendationSlotRepository", "RecommendationSlot", "slotRepository", """
    public RecommendationSlot requireByCode(String slotCode) {
        return slotRepository.findBySlotCode(slotCode).orElseThrow(() -> new BusinessException(OperationErrorCode.RECOMMEND_SLOT_NOT_FOUND));
    }
    """),
    ("HomeConfigurationDomainService", "HomeConfigurationRepository", "HomeConfiguration", "homeConfigurationRepository", """
    public HomeConfiguration requirePublished(String channel) {
        return homeConfigurationRepository.findPublishedByChannel(channel)
                .orElseThrow(() -> new BusinessException(OperationErrorCode.HOME_CONFIG_NOT_FOUND));
    }
    """),
    ("StartupPageDomainService", "StartupPageRepository", "StartupPage", "startupPageRepository", ""),
    ("SensitiveWordDomainService", "SensitiveWordRepository", "SensitiveWord", "sensitiveWordRepository", """
    public SensitiveWord require(Long id) {
        return sensitiveWordRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.SENSITIVE_WORD_NOT_FOUND));
    }
    """),
    ("AppVersionDomainService", "AppVersionRepository", "AppVersion", "appVersionRepository", """
    public AppVersion require(Long id) {
        return appVersionRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.APP_VERSION_NOT_FOUND));
    }
    """),
]:
    name, repo, model, field, extra = svc
    add_main(f"domain/service/{name}.java", f"""
package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.{model};
import com.novaplay.module.operation.domain.repository.{repo};

public class {name} {{
    private final {repo} {field};

    public {name}({repo} {field}) {{
        this.{field} = {field};
    }}
{extra}
}}
""")

add_main("application/assembler/OperationAssembler.java", """
package com.novaplay.module.operation.application.assembler;

import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.model.*;
import java.util.List;
import java.util.stream.Collectors;

public final class OperationAssembler {
    private OperationAssembler() {}

    public static BannerDTO toBannerDTO(Banner b) {
        BannerDTO dto = new BannerDTO();
        dto.setBannerId(b.getId());
        dto.setSlotCode(b.getSlotCode());
        dto.setTitle(b.getTitle());
        dto.setImageUrl(b.getImageUrl());
        if (b.getLinkTarget() != null) {
            dto.setLinkType(b.getLinkTarget().getLinkType());
            dto.setLinkValue(b.getLinkTarget().getLinkValue());
        }
        dto.setSortOrder(b.getSortOrder() == null ? 0 : b.getSortOrder().getValue());
        if (b.getTimeWindow() != null) {
            dto.setStartAt(b.getTimeWindow().getStartAt());
            dto.setEndAt(b.getTimeWindow().getEndAt());
        }
        dto.setStatus(b.getStatus() == null ? null : b.getStatus().name());
        return dto;
    }

    public static AnnouncementDTO toAnnouncementDTO(Announcement a) {
        AnnouncementDTO dto = new AnnouncementDTO();
        dto.setAnnouncementId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setContent(a.getContent());
        dto.setCategory(a.getCategory());
        dto.setStatus(a.getStatus() == null ? null : a.getStatus().name());
        dto.setPinned(a.isPinned());
        dto.setPinOrder(a.getPinOrder());
        dto.setPublishedAt(a.getPublishedAt());
        dto.setReadCount(a.getReadCount());
        dto.setCoverUrl(a.getCoverUrl());
        return dto;
    }

    public static CampaignDTO toCampaignDTO(Campaign c) {
        CampaignDTO dto = new CampaignDTO();
        dto.setCampaignId(c.getId());
        dto.setCampaignCode(c.getCampaignCode());
        dto.setTitle(c.getTitle());
        dto.setDescription(c.getDescription());
        dto.setCampaignType(c.getCampaignType() == null ? null : c.getCampaignType().name());
        dto.setCoverUrl(c.getCoverUrl());
        if (c.getTimeWindow() != null) {
            dto.setStartAt(c.getTimeWindow().getStartAt());
            dto.setEndAt(c.getTimeWindow().getEndAt());
        }
        dto.setStatus(c.getStatus() == null ? null : c.getStatus().name());
        dto.setParticipantCount(c.getParticipantCount());
        dto.setRuleSummary(c.getRuleSummary());
        return dto;
    }

    public static CampaignSummaryDTO toCampaignSummaryDTO(Campaign c) {
        CampaignSummaryDTO dto = new CampaignSummaryDTO();
        dto.setCampaignId(c.getId());
        dto.setCampaignCode(c.getCampaignCode());
        dto.setTitle(c.getTitle());
        dto.setCampaignType(c.getCampaignType() == null ? null : c.getCampaignType().name());
        dto.setCoverUrl(c.getCoverUrl());
        dto.setStatus(c.getStatus() == null ? null : c.getStatus().name());
        if (c.getTimeWindow() != null) {
            dto.setStartAt(c.getTimeWindow().getStartAt());
            dto.setEndAt(c.getTimeWindow().getEndAt());
        }
        return dto;
    }

    public static RecommendationSlotDTO toRecommendSlotDTO(RecommendationSlot slot) {
        RecommendationSlotDTO dto = new RecommendationSlotDTO();
        dto.setSlotCode(slot.getSlotCode());
        dto.setSlotName(slot.getSlotName());
        dto.setStatus(slot.getStatus() == null ? null : slot.getStatus().name());
        dto.setDescription(slot.getDescription());
        if (slot.getItems() != null) {
            dto.setItems(slot.getItems().stream().map(OperationAssembler::toRecommendItemDTO).collect(Collectors.toList()));
        }
        return dto;
    }

    public static RecommendItemDTO toRecommendItemDTO(RecommendItem item) {
        RecommendItemDTO dto = new RecommendItemDTO();
        dto.setItemId(item.getId());
        if (item.getTargetRef() != null) {
            dto.setTargetType(item.getTargetRef().getTargetType());
            dto.setTargetId(item.getTargetRef().getTargetId());
        }
        dto.setTitle(item.getTitle());
        dto.setCoverUrl(item.getCoverUrl());
        dto.setSortOrder(item.getSortOrder());
        if (item.getTimeWindow() != null) {
            dto.setStartAt(item.getTimeWindow().getStartAt());
            dto.setEndAt(item.getTimeWindow().getEndAt());
        }
        dto.setStatus(item.getStatus());
        return dto;
    }

    public static HomeConfigurationDTO toHomeConfigDTO(HomeConfiguration config) {
        HomeConfigurationDTO dto = new HomeConfigurationDTO();
        dto.setConfigId(config.getId());
        dto.setChannel(config.getChannel());
        dto.setConfigName(config.getConfigName());
        dto.setStatus(config.getStatus() == null ? null : config.getStatus().name());
        dto.setTabConfigJson(config.getTabConfigJson());
        dto.setFeedConfigJson(config.getFeedConfigJson());
        dto.setDecorationJson(config.getDecorationJson());
        dto.setPublishedAt(config.getPublishedAt());
        if (config.getModules() != null) {
            dto.setModules(config.getModules().stream().map(m -> {
                HomeModuleDTO md = new HomeModuleDTO();
                md.setModuleCode(m.getModuleCode());
                md.setModuleType(m.getModuleType());
                md.setTitle(m.getTitle());
                md.setSortOrder(m.getSortOrder());
                md.setVisible(m.isVisible());
                md.setModuleJson(m.getModuleJson());
                return md;
            }).collect(Collectors.toList()));
        }
        return dto;
    }

    public static StartupPageDTO toStartupPageDTO(StartupPage page) {
        StartupPageDTO dto = new StartupPageDTO();
        dto.setStartupPageId(page.getId());
        dto.setPlatform(page.getPlatform());
        dto.setTitle(page.getTitle());
        dto.setMediaUrl(page.getMediaUrl());
        dto.setMediaType(page.getMediaType());
        dto.setDisplaySeconds(page.getDisplaySeconds());
        dto.setSkipSeconds(page.getSkipSeconds());
        if (page.getLinkTarget() != null) {
            dto.setLinkType(page.getLinkTarget().getLinkType());
            dto.setLinkValue(page.getLinkTarget().getLinkValue());
        }
        if (page.getTimeWindow() != null) {
            dto.setStartAt(page.getTimeWindow().getStartAt());
            dto.setEndAt(page.getTimeWindow().getEndAt());
        }
        dto.setStatus(page.getStatus());
        dto.setSortOrder(page.getSortOrder());
        return dto;
    }

    public static AppVersionCheckDTO toVersionCheckDTO(AppVersion latest, int currentCode) {
        AppVersionCheckDTO dto = new AppVersionCheckDTO();
        if (latest == null) {
            dto.setNeedUpdate(false);
            dto.setForceUpdate(false);
            return dto;
        }
        dto.setNeedUpdate(latest.needsUpdate(currentCode));
        dto.setForceUpdate(latest.isForceUpdate());
        dto.setLatestVersionName(latest.getVersionName());
        dto.setLatestVersionCode(latest.getVersionCode());
        dto.setDownloadUrl(latest.getDownloadUrl());
        dto.setReleaseNotes(latest.getReleaseNotes());
        return dto;
    }

    public static SensitiveMatchDTO match(List<SensitiveWord> words, String text) {
        SensitiveMatchDTO dto = new SensitiveMatchDTO();
        if (text == null || text.isBlank() || words == null) {
            dto.setMatched(false);
            dto.setHitWords(List.of());
            return dto;
        }
        String lower = text.toLowerCase();
        List<String> hits = words.stream()
                .filter(w -> lower.contains(w.getWordNormalized()))
                .map(SensitiveWord::getWord)
                .collect(Collectors.toList());
        dto.setHitWords(hits);
        dto.setMatched(!hits.isEmpty());
        dto.setMaxLevel(hits.isEmpty() ? null : words.stream()
                .filter(w -> lower.contains(w.getWordNormalized()))
                .map(SensitiveWord::getLevel).findFirst().orElse("WARN"));
        return dto;
    }
}
""")

exec(open(Path(__file__).with_name("_generate_operation_biz_rest4.py"), encoding="utf-8").read())
