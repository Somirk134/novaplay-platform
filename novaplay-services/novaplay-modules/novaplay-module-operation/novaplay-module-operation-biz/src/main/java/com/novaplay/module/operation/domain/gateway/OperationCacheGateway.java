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
