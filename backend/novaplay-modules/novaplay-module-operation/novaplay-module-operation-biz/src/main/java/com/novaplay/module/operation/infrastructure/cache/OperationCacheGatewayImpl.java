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
@Profile("!standalone")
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
