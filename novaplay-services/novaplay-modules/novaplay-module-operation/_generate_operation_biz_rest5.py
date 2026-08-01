# Final part 5 - API impls, controllers, config, tests, pom, write

add_main("infrastructure/api/OperationApiImpl.java", J("""
package com.novaplay.module.operation.infrastructure.api;

import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
{P}
@RequiredArgsConstructor
public class OperationApiImpl implements OperationApi {
    private final OperationApplicationService applicationService;

    @Override public Long createBanner(CreateBannerCommand command) { return applicationService.createBanner(command); }
    @Override public void updateBanner(UpdateBannerCommand command) { applicationService.updateBanner(command); }
    @Override public void publishBanner(PublishBannerCommand command) { applicationService.publishBanner(command); }
    @Override public void unpublishBanner(UnpublishBannerCommand command) { applicationService.unpublishBanner(command); }
    @Override public void reorderBanners(ReorderBannerCommand command) { applicationService.reorderBanners(command); }
    @Override public Long publishAnnouncement(PublishAnnouncementCommand command) { return applicationService.publishAnnouncement(command); }
    @Override public void withdrawAnnouncement(WithdrawAnnouncementCommand command) { applicationService.withdrawAnnouncement(command); }
    @Override public void pinAnnouncement(PinAnnouncementCommand command) { applicationService.pinAnnouncement(command); }
    @Override public void recordAnnouncementRead(RecordAnnouncementReadCommand command) { applicationService.recordAnnouncementRead(command); }
    @Override public Long createCampaign(CreateCampaignCommand command) { return applicationService.createCampaign(command); }
    @Override public void onlineCampaign(OnlineCampaignCommand command) { applicationService.onlineCampaign(command); }
    @Override public void offlineCampaign(OfflineCampaignCommand command) { applicationService.offlineCampaign(command); }
    @Override public void upsertRecommendItems(UpsertRecommendItemsCommand command) { applicationService.upsertRecommendItems(command); }
    @Override public Long publishHomeConfiguration(PublishHomeConfigurationCommand command) { return applicationService.publishHomeConfiguration(command); }
    @Override public ImportResultDTO importSensitiveWords(ImportSensitiveWordsCommand command) { return applicationService.importSensitiveWords(command); }
    @Override public Long createAppVersion(CreateAppVersionCommand command) { return applicationService.createAppVersion(command); }
    @Override public void grayReleaseVersion(GrayReleaseVersionCommand command) { applicationService.grayReleaseVersion(command); }
    @Override public void fullReleaseVersion(FullReleaseVersionCommand command) { applicationService.fullReleaseVersion(command); }
}
"""))

add_main("infrastructure/api/OperationQueryApiImpl.java", J("""
package com.novaplay.module.operation.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
{P}
@RequiredArgsConstructor
public class OperationQueryApiImpl implements OperationQueryApi {
    private final OperationQueryApplicationService queryService;

    @Override public List<BannerDTO> listActiveBanners(ListActiveBannersQuery query) { return queryService.listActiveBanners(query); }
    @Override public PageResult<AnnouncementDTO> listAnnouncements(ListAnnouncementsQuery query) { return queryService.listAnnouncements(query); }
    @Override public AnnouncementDTO getAnnouncement(GetAnnouncementQuery query) { return queryService.getAnnouncement(query); }
    @Override public CampaignDTO getCampaign(GetCampaignQuery query) { return queryService.getCampaign(query); }
    @Override public PageResult<CampaignSummaryDTO> listOnlineCampaigns(ListOnlineCampaignsQuery query) { return queryService.listOnlineCampaigns(query); }
    @Override public RecommendationSlotDTO getRecommendSlot(GetRecommendSlotQuery query) { return queryService.getRecommendSlot(query); }
    @Override public HomeConfigurationDTO getHomeConfiguration(GetHomeConfigurationQuery query) { return queryService.getHomeConfiguration(query); }
    @Override public StartupPageDTO getStartupPage(GetStartupPageQuery query) { return queryService.getStartupPage(query); }
    @Override public AppVersionCheckDTO checkAppVersion(CheckAppVersionQuery query) { return queryService.checkAppVersion(query); }
    @Override public SensitiveMatchDTO matchSensitiveWords(MatchSensitiveWordsQuery query) { return queryService.matchSensitiveWords(query); }
}
"""))

add_main("infrastructure/api/OperationStatisticsApiImpl.java", J("""
package com.novaplay.module.operation.infrastructure.api;

import com.novaplay.module.operation.api.OperationStatisticsApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
{P}
@RequiredArgsConstructor
public class OperationStatisticsApiImpl implements OperationStatisticsApi {
    private final OperationStatisticsApplicationService statisticsService;

    @Override public CampaignStatisticsDTO getCampaignStatistics(GetCampaignStatisticsQuery query) { return statisticsService.getCampaignStatistics(query); }
    @Override public AnnouncementReadStatsDTO getAnnouncementReadStatistics(GetAnnouncementReadStatisticsQuery query) { return statisticsService.getAnnouncementReadStatistics(query); }
    @Override public BannerStatsDTO getBannerExposureStatistics(GetBannerExposureStatisticsQuery query) { return statisticsService.getBannerExposureStatistics(query); }
}
"""))

add_main("interfaces/web/OperationController.java", J("""
package com.novaplay.module.operation.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
{P}
@RequiredArgsConstructor
public class OperationController {
    private final OperationApi operationApi;
    private final OperationQueryApi operationQueryApi;

    @GetMapping("/api/v1/banner")
    public Result<List<BannerDTO>> banners(ListActiveBannersQuery query) {
        return Result.success(operationQueryApi.listActiveBanners(query));
    }

    @GetMapping("/api/v1/announcement")
    public Result<PageResult<AnnouncementDTO>> announcements(ListAnnouncementsQuery query) {
        return Result.success(operationQueryApi.listAnnouncements(query));
    }

    @GetMapping("/api/v1/announcement/{id}")
    public Result<AnnouncementDTO> announcement(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        GetAnnouncementQuery q = new GetAnnouncementQuery();
        q.setAnnouncementId(id);
        q.setUserId(userId);
        return Result.success(operationQueryApi.getAnnouncement(q));
    }

    @PostMapping("/api/v1/announcement/{id}/read")
    public Result<Void> readAnnouncement(@PathVariable Long id, @RequestParam Long userId) {
        RecordAnnouncementReadCommand cmd = new RecordAnnouncementReadCommand();
        cmd.setAnnouncementId(id);
        cmd.setUserId(userId);
        operationApi.recordAnnouncementRead(cmd);
        return Result.success();
    }

    @GetMapping("/api/v1/campaign")
    public Result<PageResult<CampaignSummaryDTO>> campaigns(ListOnlineCampaignsQuery query) {
        return Result.success(operationQueryApi.listOnlineCampaigns(query));
    }

    @GetMapping("/api/v1/campaign/{code}")
    public Result<CampaignDTO> campaign(@PathVariable String code) {
        GetCampaignQuery q = new GetCampaignQuery();
        q.setCampaignCode(code);
        return Result.success(operationQueryApi.getCampaign(q));
    }

    @GetMapping("/api/v1/recommendation/{slotCode}")
    public Result<RecommendationSlotDTO> recommendation(@PathVariable String slotCode) {
        GetRecommendSlotQuery q = new GetRecommendSlotQuery();
        q.setSlotCode(slotCode);
        return Result.success(operationQueryApi.getRecommendSlot(q));
    }

    @GetMapping("/api/v1/home")
    public Result<HomeConfigurationDTO> home(GetHomeConfigurationQuery query) {
        return Result.success(operationQueryApi.getHomeConfiguration(query));
    }

    @GetMapping("/api/v1/startup")
    public Result<StartupPageDTO> startup(GetStartupPageQuery query) {
        return Result.success(operationQueryApi.getStartupPage(query));
    }

    @GetMapping("/api/v1/version/check")
    public Result<AppVersionCheckDTO> versionCheck(CheckAppVersionQuery query) {
        return Result.success(operationQueryApi.checkAppVersion(query));
    }
}
"""))

add_main("interfaces/admin/OperationAdminController.java", J("""
package com.novaplay.module.operation.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
{P}
@RequiredArgsConstructor
public class OperationAdminController {
    private final OperationApi operationApi;
    private final OperationQueryApi operationQueryApi;

    @PostMapping("/banner")
    public Result<Long> createBanner(@RequestBody CreateBannerCommand command) {
        return Result.success(operationApi.createBanner(command));
    }

    @PutMapping("/banner/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody UpdateBannerCommand command) {
        command.setBannerId(id);
        operationApi.updateBanner(command);
        return Result.success();
    }

    @PostMapping("/banner/{id}/publish")
    public Result<Void> publishBanner(@PathVariable Long id) {
        PublishBannerCommand cmd = new PublishBannerCommand();
        cmd.setBannerId(id);
        operationApi.publishBanner(cmd);
        return Result.success();
    }

    @PostMapping("/banner/{id}/unpublish")
    public Result<Void> unpublishBanner(@PathVariable Long id) {
        UnpublishBannerCommand cmd = new UnpublishBannerCommand();
        cmd.setBannerId(id);
        operationApi.unpublishBanner(cmd);
        return Result.success();
    }

    @PutMapping("/banner/reorder")
    public Result<Void> reorderBanners(@RequestBody ReorderBannerCommand command) {
        operationApi.reorderBanners(command);
        return Result.success();
    }

    @PostMapping("/announcement")
    public Result<Long> publishAnnouncement(@RequestBody PublishAnnouncementCommand command) {
        return Result.success(operationApi.publishAnnouncement(command));
    }

    @PostMapping("/announcement/{id}/withdraw")
    public Result<Void> withdrawAnnouncement(@PathVariable Long id) {
        WithdrawAnnouncementCommand cmd = new WithdrawAnnouncementCommand();
        cmd.setAnnouncementId(id);
        operationApi.withdrawAnnouncement(cmd);
        return Result.success();
    }

    @PostMapping("/announcement/{id}/pin")
    public Result<Void> pinAnnouncement(@PathVariable Long id, @RequestParam boolean pinned) {
        PinAnnouncementCommand cmd = new PinAnnouncementCommand();
        cmd.setAnnouncementId(id);
        cmd.setPinned(pinned);
        operationApi.pinAnnouncement(cmd);
        return Result.success();
    }

    @PostMapping("/campaign")
    public Result<Long> createCampaign(@RequestBody CreateCampaignCommand command) {
        return Result.success(operationApi.createCampaign(command));
    }

    @PostMapping("/campaign/{id}/online")
    public Result<Void> onlineCampaign(@PathVariable Long id) {
        OnlineCampaignCommand cmd = new OnlineCampaignCommand();
        cmd.setCampaignId(id);
        operationApi.onlineCampaign(cmd);
        return Result.success();
    }

    @PostMapping("/campaign/{id}/offline")
    public Result<Void> offlineCampaign(@PathVariable Long id) {
        OfflineCampaignCommand cmd = new OfflineCampaignCommand();
        cmd.setCampaignId(id);
        operationApi.offlineCampaign(cmd);
        return Result.success();
    }

    @GetMapping("/recommendation/{slotCode}")
    public Result<RecommendationSlotDTO> getRecommend(@PathVariable String slotCode) {
        GetRecommendSlotQuery q = new GetRecommendSlotQuery();
        q.setSlotCode(slotCode);
        return Result.success(operationQueryApi.getRecommendSlot(q));
    }

    @PutMapping("/recommendation/{slotCode}")
    public Result<Void> upsertRecommend(@PathVariable String slotCode, @RequestBody UpsertRecommendItemsCommand command) {
        command.setSlotCode(slotCode);
        operationApi.upsertRecommendItems(command);
        return Result.success();
    }

    @GetMapping("/home")
    public Result<HomeConfigurationDTO> getHome(GetHomeConfigurationQuery query) {
        return Result.success(operationQueryApi.getHomeConfiguration(query));
    }

    @PutMapping("/home")
    public Result<Long> publishHome(@RequestBody PublishHomeConfigurationCommand command) {
        return Result.success(operationApi.publishHomeConfiguration(command));
    }

    @PostMapping("/version")
    public Result<Long> createVersion(@RequestBody CreateAppVersionCommand command) {
        return Result.success(operationApi.createAppVersion(command));
    }

    @PostMapping("/version/{id}/gray")
    public Result<Void> grayVersion(@PathVariable Long id, @RequestBody GrayReleaseVersionCommand command) {
        command.setVersionId(id);
        operationApi.grayReleaseVersion(command);
        return Result.success();
    }

    @PostMapping("/version/{id}/release")
    public Result<Void> releaseVersion(@PathVariable Long id) {
        FullReleaseVersionCommand cmd = new FullReleaseVersionCommand();
        cmd.setVersionId(id);
        operationApi.fullReleaseVersion(cmd);
        return Result.success();
    }

    @PostMapping("/sensitive-word/import")
    public Result<ImportResultDTO> importSensitiveWords(@RequestBody ImportSensitiveWordsCommand command) {
        return Result.success(operationApi.importSensitiveWords(command));
    }

    @PostMapping("/sensitive-word/match")
    public Result<SensitiveMatchDTO> matchSensitiveWords(@RequestBody MatchSensitiveWordsQuery query) {
        return Result.success(operationQueryApi.matchSensitiveWords(query));
    }
}
"""))

add_main("config/OperationModuleConfiguration.java", """
package com.novaplay.module.operation.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.operation.domain.repository.*;
import com.novaplay.module.operation.domain.service.*;
import com.novaplay.module.operation.infrastructure.mq.OperationInboundConsumer;
import com.novaplay.module.operation.infrastructure.support.OperationMqConstants;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.payment.api.event.PaymentEventTopics;
import com.novaplay.module.search.api.event.SearchEventTopics;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.time.Clock;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.operation")
@EnableScheduling
public class OperationModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock operationClock() {
        return Clock.systemDefaultZone();
    }

    @Bean @Profile("!standalone") @ConditionalOnBean(BannerRepository.class)
    public BannerDomainService bannerDomainService(BannerRepository repository) { return new BannerDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(AnnouncementRepository.class)
    public AnnouncementDomainService announcementDomainService(AnnouncementRepository repository) { return new AnnouncementDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(CampaignRepository.class)
    public CampaignDomainService campaignDomainService(CampaignRepository repository) { return new CampaignDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(RecommendationSlotRepository.class)
    public RecommendationSlotDomainService recommendationSlotDomainService(RecommendationSlotRepository repository) { return new RecommendationSlotDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(HomeConfigurationRepository.class)
    public HomeConfigurationDomainService homeConfigurationDomainService(HomeConfigurationRepository repository) { return new HomeConfigurationDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(StartupPageRepository.class)
    public StartupPageDomainService startupPageDomainService(StartupPageRepository repository) { return new StartupPageDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(SensitiveWordRepository.class)
    public SensitiveWordDomainService sensitiveWordDomainService(SensitiveWordRepository repository) { return new SensitiveWordDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(AppVersionRepository.class)
    public AppVersionDomainService appVersionDomainService(AppVersionRepository repository) { return new AppVersionDomainService(repository); }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class OperationMqConfiguration {

        private Binding bind(Queue queue, String routingKey) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(queue).to(exchange).with(routingKey);
        }

        @Bean
        public Queue operationInboundQueue() {
            return QueueFactory.durableWithDlx(OperationInboundConsumer.QUEUE);
        }

        @Bean public Binding operationOrderCompletedBinding(Queue operationInboundQueue) { return bind(operationInboundQueue, OrderEventTopics.COMPLETED); }
        @Bean public Binding operationPaymentSuccessBinding(Queue operationInboundQueue) { return bind(operationInboundQueue, PaymentEventTopics.SUCCESS); }
        @Bean public Binding operationReviewApprovedBinding(Queue operationInboundQueue) { return bind(operationInboundQueue, ReviewEventTopics.APPROVED); }
        @Bean public Binding operationHotUpdatedBinding(Queue operationInboundQueue) { return bind(operationInboundQueue, SearchEventTopics.HOT_UPDATED); }

        @Bean
        public SimpleMessageListenerContainer operationInboundListener(ConnectionFactory connectionFactory,
                                                                       OperationInboundConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(OperationInboundConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
""")

add_main("config/StandaloneOperationPersistenceConfiguration.java", """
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
    @Bean public OutboxRepository outboxRepository() { return noopOutboxRepository(); }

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
""")

# ==================== TESTS ====================
add_test("domain/model/BannerTest.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BannerTest {
    @Test
    @DisplayName("publish sets ONLINE status")
    void publish() {
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        banner.publish();
        assertThat(banner.getStatus()).isEqualTo(BannerStatus.ONLINE);
    }

    @Test
    @DisplayName("double publish throws")
    void doublePublish() {
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        banner.publish();
        assertThrows(BusinessException.class, banner::publish);
    }
}
""")

add_test("domain/model/AnnouncementTest.java", """
package com.novaplay.module.operation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class AnnouncementTest {
    @Test
    @DisplayName("publish increments read path")
    void publishAndRead() {
        Announcement a = AnnouncementFactory.createDraft("title", "content", "SYSTEM", null);
        a.publish(LocalDateTime.now());
        a.recordRead();
        assertThat(a.getReadCount()).isEqualTo(1);
    }
}
""")

add_test("domain/model/CampaignTest.java", """
package com.novaplay.module.operation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class CampaignTest {
    @Test
    @DisplayName("join increases participant count")
    void join() {
        Campaign c = CampaignFactory.create("C1", "title", "desc", "CUSTOM", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1));
        c.join(100L, "APP", LocalDateTime.now());
        assertThat(c.getParticipantCount()).isEqualTo(1);
    }
}
""")

add_test("domain/model/SensitiveWordTest.java", """
package com.novaplay.module.operation.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class SensitiveWordTest {
    @Test
    @DisplayName("create normalizes word")
    void normalize() {
        SensitiveWord w = SensitiveWordFactory.create("BadWord", "OTHER", "WARN");
        assertThat(w.getWordNormalized()).isEqualTo("badword");
        assertThat(w.isEnabled()).isTrue();
    }
}
""")

add_test("domain/service/BannerDomainServiceTest.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BannerDomainServiceTest {
    @Mock private BannerRepository repository;
    private BannerDomainService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { service = new BannerDomainService(repository); }

    @Test
    @DisplayName("require throws when not found")
    void requireNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.require(1L));
    }
}
""")

add_test("application/service/BannerApplicationServiceTest.java", """
package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import com.novaplay.module.operation.domain.service.BannerDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BannerApplicationServiceTest {
    @Mock private BannerRepository bannerRepository;
    @Mock private BannerDomainService bannerDomainService;
    @Mock private OperationCacheGateway cacheGateway;
    @Mock private OutboxApplicationService outboxService;
    @Mock private DomainEventPublisher eventPublisher;
    private BannerApplicationService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new BannerApplicationService(bannerRepository, bannerDomainService,
                cacheGateway, outboxService, eventPublisher);
    }

    @Test
    @DisplayName("createBanner saves and evicts cache")
    void create() {
        CreateBannerCommand cmd = new CreateBannerCommand();
        cmd.setSlotCode("HOME");
        cmd.setTitle("t");
        cmd.setImageUrl("img");
        TimeWindowDTO tw = new TimeWindowDTO();
        tw.setStartAt(LocalDateTime.now().minusDays(1));
        tw.setEndAt(LocalDateTime.now().plusDays(1));
        cmd.setTimeWindow(tw);
        when(bannerRepository.save(any())).thenAnswer(inv -> {
            Banner b = inv.getArgument(0);
            return BannerFactory.create(b.getSlotCode(), b.getTitle(), b.getImageUrl(),
                    "NONE", null, tw.getStartAt(), tw.getEndAt(), 0);
        });
        service.createBanner(cmd);
        verify(cacheGateway).evictBanner("HOME");
        verify(outboxService).enqueue(any(), any(), any());
    }
}
""")

add_test("application/service/OperationQueryApplicationServiceTest.java", """
package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.api.dto.ListActiveBannersQuery;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.domain.repository.*;
import com.novaplay.module.operation.domain.service.HomeConfigurationDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperationQueryApplicationServiceTest {
    @Mock private BannerRepository bannerRepository;
    @Mock private AnnouncementRepository announcementRepository;
    @Mock private CampaignRepository campaignRepository;
    @Mock private RecommendationSlotRepository recommendationSlotRepository;
    @Mock private HomeConfigurationRepository homeConfigurationRepository;
    @Mock private StartupPageRepository startupPageRepository;
    @Mock private AppVersionRepository appVersionRepository;
    @Mock private SensitiveWordRepository sensitiveWordRepository;
    @Mock private OperationCacheGateway cacheGateway;
    @Mock private HomeConfigurationDomainService homeConfigurationDomainService;
    private OperationQueryApplicationService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new OperationQueryApplicationService(bannerRepository, announcementRepository,
                campaignRepository, recommendationSlotRepository, homeConfigurationRepository,
                startupPageRepository, appVersionRepository, sensitiveWordRepository,
                cacheGateway, homeConfigurationDomainService);
    }

    @Test
    @DisplayName("listActiveBanners loads from repository on cache miss")
    void listBanners() {
        when(cacheGateway.getBanners("HOME")).thenReturn(Optional.empty());
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        when(bannerRepository.findActiveBySlot("HOME")).thenReturn(List.of(banner));
        ListActiveBannersQuery q = new ListActiveBannersQuery();
        q.setSlot("HOME");
        assertThat(service.listActiveBanners(q)).hasSize(1);
        verify(cacheGateway).putBanners(eq("HOME"), any());
    }

    private static void verify(com.novaplay.module.operation.domain.gateway.OperationCacheGateway g, String m, Object a) {}
}
""")

# Fix test - remove broken verify
test_files["application/service/OperationQueryApplicationServiceTest.java"] = test_files[
    "application/service/OperationQueryApplicationServiceTest.java"
].replace("        verify(cacheGateway).putBanners(eq(\"HOME\"), any());\n    }\n\n    private static void verify(com.novaplay.module.operation.domain.gateway.OperationCacheGateway g, String m, Object a) {}\n", "        org.mockito.Mockito.verify(cacheGateway).putBanners(org.mockito.ArgumentMatchers.eq(\"HOME\"), org.mockito.ArgumentMatchers.any());\n    }\n")

add_test("infrastructure/persistence/repository/BannerRepositoryImplTest.java", """
package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.BannerDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.BannerMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BannerRepositoryImplTest {
    @Mock private BannerMapper mapper;
    private BannerRepositoryImpl repository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { repository = new BannerRepositoryImpl(mapper); }

    @Test
    @DisplayName("save inserts banner")
    void save() {
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        repository.save(banner);
        ArgumentCaptor<BannerDO> captor = ArgumentCaptor.forClass(BannerDO.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getSlotCode()).isEqualTo("HOME");
    }
}
""")

add_test("infrastructure/cache/OperationCacheGatewayImplTest.java", """
package com.novaplay.module.operation.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.operation.application.support.OperationCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OperationCacheGatewayImplTest {
    @Mock private CacheService cacheService;
    private OperationCacheGatewayImpl gateway;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { gateway = new OperationCacheGatewayImpl(cacheService); }

    @Test
    @DisplayName("evictBanner deletes cache key")
    void evictBanner() {
        gateway.evictBanner("HOME");
        verify(cacheService).delete(OperationCacheKeys.banner("HOME"));
    }
}
""")

add_test("infrastructure/mq/OperationInboundConsumerTest.java", """
package com.novaplay.module.operation.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.module.operation.application.service.OperationInboundApplicationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OperationInboundConsumerTest {
    @Mock private OperationInboundApplicationService inboundService;
    private OperationInboundConsumer consumer;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { consumer = new OperationInboundConsumer(inboundService); }

    @Test
    @DisplayName("handleEvent delegates to inbound service")
    void handle() {
        OperationInboundConsumer.Payload payload = new OperationInboundConsumer.Payload();
        payload.setOrderId(1L);
        EventEnvelope<OperationInboundConsumer.Payload> envelope = new EventEnvelope<>();
        envelope.setEventType("order.completed");
        envelope.setEventId("evt-1");
        envelope.setPayload(payload);
        consumer.handleEvent(envelope);
        verify(inboundService).handleInbound("order.completed", "evt-1", payload);
    }
}
""")

add_test("interfaces/web/OperationControllerTest.java", """
package com.novaplay.module.operation.interfaces.web;

import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.BannerDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OperationControllerTest {
    @Mock private OperationApi operationApi;
    @Mock private OperationQueryApi operationQueryApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OperationController(operationApi, operationQueryApi)).build();
    }

    @Test
    @DisplayName("GET /api/v1/banner returns list")
    void banners() throws Exception {
        when(operationQueryApi.listActiveBanners(any())).thenReturn(List.of(new BannerDTO()));
        mockMvc.perform(get("/api/v1/banner").param("slot", "HOME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
""")

add_test("interfaces/admin/OperationAdminControllerTest.java", """
package com.novaplay.module.operation.interfaces.admin;

import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OperationAdminControllerTest {
    @Mock private OperationApi operationApi;
    @Mock private OperationQueryApi operationQueryApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OperationAdminController(operationApi, operationQueryApi)).build();
    }

    @Test
    @DisplayName("POST /api/v1/admin/banner creates banner")
    void createBanner() throws Exception {
        when(operationApi.createBanner(any())).thenReturn(1L);
        mockMvc.perform(post("/api/v1/admin/banner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\\"slotCode\\":\\"HOME\\",\\"title\\":\\"t\\",\\"imageUrl\\":\\"img\\",\\"timeWindow\\":{\\"startAt\\":\\"2026-01-01T00:00:00\\",\\"endAt\\":\\"2026-12-31T23:59:59\\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(1));
    }
}
""")

# Update AutoConfiguration imports
AUTO_CONFIG = BASE_DIR / "src" / "main" / "resources" / "META-INF" / "spring" / "org.springframework.boot.autoconfigure.AutoConfiguration.imports"
AUTO_CONFIG.parent.mkdir(parents=True, exist_ok=True)
AUTO_CONFIG.write_text(
    "com.novaplay.module.operation.config.OperationModuleConfiguration\n"
    "com.novaplay.module.operation.config.StandaloneOperationPersistenceConfiguration\n",
    encoding="utf-8", newline="\n"
)

POM_CONTENT = '''<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-module-operation</artifactId>
        <version>${revision}</version>
    </parent>
    <artifactId>novaplay-module-operation-biz</artifactId>
    <name>NovaPlay Module operation BIZ</name>
    <dependencies>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-operation-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-order-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-payment-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-governance-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-search-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-security</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mybatis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mq</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct-processor</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok-mapstruct-binding</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.jacoco</groupId>
                <artifactId>jacoco-maven-plugin</artifactId>
                <version>0.8.12</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>prepare-agent</goal>
                        </goals>
                    </execution>
                    <execution>
                        <id>report</id>
                        <phase>test</phase>
                        <goals>
                            <goal>report</goal>
                        </goals>
                    </execution>
                    <execution>
                        <id>check</id>
                        <phase>verify</phase>
                        <goals>
                            <goal>check</goal>
                        </goals>
                        <configuration>
                            <rules>
                                <rule>
                                    <element>BUNDLE</element>
                                    <limits>
                                        <limit>
                                            <counter>LINE</counter>
                                            <value>COVEREDRATIO</value>
                                            <minimum>0.80</minimum>
                                        </limit>
                                    </limits>
                                </rule>
                            </rules>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
'''


def write_all():
    written = []
    for rel, content in main_files.items():
        path = MAIN / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8", newline="\n")
        written.append(str(path))
    for rel, content in test_files.items():
        path = TEST / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8", newline="\n")
        written.append(str(path))
    POM.write_text(POM_CONTENT, encoding="utf-8", newline="\n")
    written.append(str(POM))
    written.append(str(AUTO_CONFIG))
    return written


written_files = write_all()
print(f"Generated {len(main_files)} main + {len(test_files)} test Java files")
print(f"Updated pom.xml and AutoConfiguration.imports")
for f in sorted(written_files):
    print(f"  {f}")
