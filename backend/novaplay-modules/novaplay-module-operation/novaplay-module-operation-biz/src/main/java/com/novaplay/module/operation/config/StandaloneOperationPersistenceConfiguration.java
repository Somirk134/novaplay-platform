package com.novaplay.module.operation.config;

import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneOperationPersistenceConfiguration {

    @Bean public BannerRepository bannerRepository() { return noopBannerRepository(); }
    @Bean public AnnouncementRepository announcementRepository() { return noopAnnouncementRepository(); }
    @Bean public CampaignRepository campaignRepository() { return noopCampaignRepository(); }
    @Bean public RecommendationSlotRepository recommendationSlotRepository() { return noopRecommendationSlotRepository(); }
    @Bean public HomeConfigurationRepository homeConfigurationRepository() { return noopHomeConfigurationRepository(); }
    @Bean public StartupPageRepository startupPageRepository() { return noopStartupPageRepository(); }
    @Bean public SensitiveWordRepository sensitiveWordRepository() { return noopSensitiveWordRepository(); }
    @Bean public AppVersionRepository appVersionRepository() { return noopAppVersionRepository(); }
    @Bean public OutboxRepository operationOutboxRepository() { return noopOutboxRepository(); }

    private BannerRepository noopBannerRepository() {
        return new BannerRepository() {
            @Override public Optional<Banner> findById(Long id) { return Optional.empty(); }
            @Override public List<Banner> findBySlot(String slotCode) { return List.of(); }
            @Override public List<Banner> findActiveBySlot(String slotCode) { return List.of(); }
            @Override public Banner save(Banner banner) { return banner; }
            @Override public void update(Banner banner) { }
            @Override public void deleteById(Long id) { }
        };
    }

    private AnnouncementRepository noopAnnouncementRepository() {
        return new AnnouncementRepository() {
            @Override public Optional<Announcement> findById(Long id) { return Optional.empty(); }
            @Override public List<Announcement> findPublished(String category, int offset, int limit) { return List.of(); }
            @Override public long countPublished(String category) { return 0L; }
            @Override public long countPinned(String category) { return 0L; }
            @Override public Announcement save(Announcement announcement) { return announcement; }
            @Override public void update(Announcement announcement) { }
            @Override public boolean existsRead(Long announcementId, Long userId) { return false; }
            @Override public void saveRead(Long announcementId, Long userId) { }
        };
    }

    private CampaignRepository noopCampaignRepository() {
        return new CampaignRepository() {
            @Override public Optional<Campaign> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Campaign> findByCode(String campaignCode) { return Optional.empty(); }
            @Override public boolean existsByCode(String campaignCode) { return false; }
            @Override public List<Campaign> findOnline(int offset, int limit) { return List.of(); }
            @Override public long countOnline() { return 0L; }
            @Override public Campaign save(Campaign campaign) { return campaign; }
            @Override public void update(Campaign campaign) { }
        };
    }

    private RecommendationSlotRepository noopRecommendationSlotRepository() {
        return new RecommendationSlotRepository() {
            @Override public Optional<RecommendationSlot> findBySlotCode(String slotCode) { return Optional.empty(); }
            @Override public Optional<RecommendationSlot> findById(Long id) { return Optional.empty(); }
            @Override public RecommendationSlot save(RecommendationSlot slot) { return slot; }
            @Override public void update(RecommendationSlot slot) { }
        };
    }

    private HomeConfigurationRepository noopHomeConfigurationRepository() {
        return new HomeConfigurationRepository() {
            @Override public Optional<HomeConfiguration> findPublishedByChannel(String channel) { return Optional.empty(); }
            @Override public Optional<HomeConfiguration> findById(Long id) { return Optional.empty(); }
            @Override public HomeConfiguration save(HomeConfiguration config) { return config; }
            @Override public void update(HomeConfiguration config) { }
            @Override public void unpublishChannel(String channel) { }
        };
    }

    private StartupPageRepository noopStartupPageRepository() {
        return new StartupPageRepository() {
            @Override public List<StartupPage> findActiveByPlatform(String platform) { return List.of(); }
            @Override public Optional<StartupPage> findById(Long id) { return Optional.empty(); }
            @Override public StartupPage save(StartupPage page) { return page; }
            @Override public void update(StartupPage page) { }
            @Override public List<StartupPage> findAll() { return List.of(); }
        };
    }

    private SensitiveWordRepository noopSensitiveWordRepository() {
        return new SensitiveWordRepository() {
            @Override public Optional<SensitiveWord> findById(Long id) { return Optional.empty(); }
            @Override public Optional<SensitiveWord> findByNormalized(String wordNormalized, String category) { return Optional.empty(); }
            @Override public List<SensitiveWord> findEnabled() { return List.of(); }
            @Override public SensitiveWord save(SensitiveWord word) { return word; }
            @Override public void update(SensitiveWord word) { }
            @Override public void deleteById(Long id) { }
            @Override public void saveBatch(List<SensitiveWord> words) { }
        };
    }

    private AppVersionRepository noopAppVersionRepository() {
        return new AppVersionRepository() {
            @Override public Optional<AppVersion> findById(Long id) { return Optional.empty(); }
            @Override public Optional<AppVersion> findLatestEffective(String platform) { return Optional.empty(); }
            @Override public boolean existsByPlatformAndCode(String platform, int versionCode) { return false; }
            @Override public List<AppVersion> findByPlatform(String platform) { return List.of(); }
            @Override public AppVersion save(AppVersion version) { return version; }
            @Override public void update(AppVersion version) { }
        };
    }

    private OutboxRepository noopOutboxRepository() {
        return new OutboxRepository() {
            @Override public OperationOutboxEvent save(OperationOutboxEvent event) { return event; }
            @Override public void update(OperationOutboxEvent event) { }
            @Override public List<OperationOutboxEvent> findPending(LocalDateTime before, int limit) { return List.of(); }
        };
    }
}
