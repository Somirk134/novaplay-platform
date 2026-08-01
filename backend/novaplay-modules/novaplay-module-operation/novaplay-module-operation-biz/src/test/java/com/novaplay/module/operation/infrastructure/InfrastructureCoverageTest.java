package com.novaplay.module.operation.infrastructure;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationQueryApplicationService;
import com.novaplay.module.operation.application.service.OperationStatisticsApplicationService;
import com.novaplay.module.operation.domain.enums.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import com.novaplay.module.operation.domain.repository.OutboxRepository;
import com.novaplay.module.operation.infrastructure.api.OperationApiImpl;
import com.novaplay.module.operation.infrastructure.api.OperationQueryApiImpl;
import com.novaplay.module.operation.infrastructure.api.OperationStatisticsApiImpl;
import com.novaplay.module.operation.infrastructure.cache.OperationCacheGatewayImpl;
import com.novaplay.module.operation.infrastructure.mq.OutboxRelay;
import com.novaplay.module.operation.infrastructure.mq.OutboxScheduler;
import com.novaplay.module.operation.application.service.OperationApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfrastructureCoverageTest {
    @Mock private CacheService cacheService;
    @Mock private MqPublisher mqPublisher;
    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private OutboxRepository outboxRepository;
    @Mock private OutboxRelay outboxRelay;
    @Mock private OperationApplicationService operationApplicationService;
    @Mock private OperationQueryApplicationService queryApplicationService;
    @Mock private OperationStatisticsApplicationService statisticsApplicationService;

    @Test void cacheGateway_allMethods() {
        OperationCacheGatewayImpl gateway = new OperationCacheGatewayImpl(cacheService);
        LocalDateTime now = LocalDateTime.now();
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null, now.minusDays(1), now.plusDays(1), 0);
        gateway.evictBanner("HOME");
        when(cacheService.get(anyString(), eq(List.class))).thenReturn(Optional.of(List.of(banner)));
        assertThat(gateway.getBanners("HOME")).isPresent();
        gateway.putBanners("HOME", List.of(banner));

        Announcement ann = AnnouncementFactory.createDraft("t", "c", "SYSTEM", null);
        gateway.evictAnnouncement("ALL");
        when(cacheService.get(anyString(), eq(List.class))).thenReturn(Optional.of(List.of(ann)));
        assertThat(gateway.getAnnouncements("ALL")).isPresent();
        gateway.putAnnouncements("ALL", List.of(ann));

        Campaign campaign = CampaignFactory.create("C1", "t", "d", "CUSTOM", null, now.minusDays(1), now.plusDays(1));
        gateway.evictCampaign("C1");
        when(cacheService.get(anyString(), eq(Campaign.class))).thenReturn(Optional.of(campaign));
        assertThat(gateway.getCampaign("C1")).isPresent();
        gateway.putCampaign("C1", campaign);
        gateway.evictCampaignList("ONLINE");
        when(cacheService.get(anyString(), eq(List.class))).thenReturn(Optional.of(List.of(campaign)));
        assertThat(gateway.getCampaignList("ONLINE")).isPresent();
        gateway.putCampaignList("ONLINE", List.of(campaign));

        RecommendationSlot slot = RecommendationSlotFactory.create("HOME", "home");
        gateway.evictRecommend("HOME");
        when(cacheService.get(anyString(), eq(RecommendationSlot.class))).thenReturn(Optional.of(slot));
        assertThat(gateway.getRecommendSlot("HOME")).isPresent();
        gateway.putRecommendSlot("HOME", slot);

        HomeConfiguration home = HomeConfigurationFactory.createDraft("APP", "default");
        gateway.evictHome("APP");
        when(cacheService.get(anyString(), eq(HomeConfiguration.class))).thenReturn(Optional.of(home));
        assertThat(gateway.getHome("APP")).isPresent();
        gateway.putHome("APP", home);

        StartupPage page = StartupPageFactory.create("ANDROID", "s", "m", "IMAGE", 3, 3,
                "NONE", null, now.minusDays(1), now.plusDays(1), 0);
        gateway.evictStartup("ANDROID");
        when(cacheService.get(anyString(), eq(List.class))).thenReturn(Optional.of(List.of(page)));
        assertThat(gateway.getStartup("ANDROID")).isPresent();
        gateway.putStartup("ANDROID", List.of(page));

        AppVersion version = AppVersionFactory.create("ANDROID", "1.0", 100, "FULL", false, 1, "http://d", 0, "n");
        gateway.evictVersion("ANDROID");
        when(cacheService.get(anyString(), eq(AppVersion.class))).thenReturn(Optional.of(version));
        assertThat(gateway.getVersion("ANDROID")).isPresent();
        gateway.putVersion("ANDROID", version);

        SensitiveWord word = SensitiveWordFactory.create("bad", "DEFAULT", "HIGH");
        gateway.evictSensitiveDict();
        when(cacheService.get(anyString(), eq(List.class))).thenReturn(Optional.of(List.of(word)));
        assertThat(gateway.getSensitiveDict()).isPresent();
        gateway.putSensitiveDict(List.of(word));

        when(cacheService.exists(anyString())).thenReturn(false);
        assertThat(gateway.tryMarkMqProcessed("evt-1")).isTrue();
        when(cacheService.exists(anyString())).thenReturn(true);
        assertThat(gateway.tryMarkMqProcessed("evt-2")).isFalse();
    }

    @Test void outboxRelay_andScheduler() {
        OperationOutboxEvent event = OperationOutboxEvent.builder().eventId("e1").eventType("BannerChanged")
                .routingKey("operation.banner.changed").payloadJson("{}").status(OutboxStatus.PENDING)
                .retryCount(0).nextRetryAt(LocalDateTime.now()).build();
        when(mqPublisherProvider.getIfAvailable()).thenReturn(null);
        OutboxRelay relay = new OutboxRelay(mqPublisherProvider);
        assertThat(relay.relay(event)).isFalse();

        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        doNothing().when(mqPublisher).publish(anyString(), anyString(), any(EventEnvelope.class));
        assertThat(relay.relay(event)).isTrue();

        doThrow(new RuntimeException("mq down")).when(mqPublisher).publish(anyString(), anyString(), any(EventEnvelope.class));
        assertThat(relay.relay(event)).isFalse();

        when(outboxRepository.findPending(any(), eq(50))).thenReturn(List.of(event));
        OutboxScheduler scheduler = new OutboxScheduler(outboxRepository, relay);
        scheduler.poll();
        verify(outboxRepository).update(any());
    }

    @Test void apiImpls_delegate() {
        OperationApiImpl api = new OperationApiImpl(operationApplicationService);
        when(operationApplicationService.createBanner(any())).thenReturn(1L);
        assertThat(api.createBanner(new CreateBannerCommand())).isEqualTo(1L);
        api.updateBanner(new UpdateBannerCommand());
        api.publishBanner(new PublishBannerCommand());
        api.unpublishBanner(new UnpublishBannerCommand());
        api.reorderBanners(new ReorderBannerCommand());
        api.publishAnnouncement(new PublishAnnouncementCommand());
        api.withdrawAnnouncement(new WithdrawAnnouncementCommand());
        api.pinAnnouncement(new PinAnnouncementCommand());
        api.recordAnnouncementRead(new RecordAnnouncementReadCommand());
        api.createCampaign(new CreateCampaignCommand());
        api.onlineCampaign(new OnlineCampaignCommand());
        api.offlineCampaign(new OfflineCampaignCommand());
        api.upsertRecommendItems(new UpsertRecommendItemsCommand());
        api.publishHomeConfiguration(new PublishHomeConfigurationCommand());
        api.importSensitiveWords(new ImportSensitiveWordsCommand());
        api.createAppVersion(new CreateAppVersionCommand());
        api.grayReleaseVersion(new GrayReleaseVersionCommand());
        api.fullReleaseVersion(new FullReleaseVersionCommand());

        OperationQueryApiImpl queryApi = new OperationQueryApiImpl(queryApplicationService);
        when(queryApplicationService.listActiveBanners(any())).thenReturn(List.of());
        when(queryApplicationService.listAnnouncements(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.getAnnouncement(any())).thenReturn(new AnnouncementDTO());
        when(queryApplicationService.getCampaign(any())).thenReturn(new CampaignDTO());
        when(queryApplicationService.listOnlineCampaigns(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.getRecommendSlot(any())).thenReturn(new RecommendationSlotDTO());
        when(queryApplicationService.getHomeConfiguration(any())).thenReturn(new HomeConfigurationDTO());
        when(queryApplicationService.getStartupPage(any())).thenReturn(new StartupPageDTO());
        when(queryApplicationService.checkAppVersion(any())).thenReturn(new AppVersionCheckDTO());
        when(queryApplicationService.matchSensitiveWords(any())).thenReturn(new SensitiveMatchDTO());
        assertThat(queryApi.listActiveBanners(new ListActiveBannersQuery())).isEmpty();
        queryApi.listAnnouncements(new ListAnnouncementsQuery());
        queryApi.getAnnouncement(new GetAnnouncementQuery());
        queryApi.getCampaign(new GetCampaignQuery());
        queryApi.listOnlineCampaigns(new ListOnlineCampaignsQuery());
        queryApi.getRecommendSlot(new GetRecommendSlotQuery());
        queryApi.getHomeConfiguration(new GetHomeConfigurationQuery());
        queryApi.getStartupPage(new GetStartupPageQuery());
        queryApi.checkAppVersion(new CheckAppVersionQuery());
        queryApi.matchSensitiveWords(new MatchSensitiveWordsQuery());

        OperationStatisticsApiImpl statsApi = new OperationStatisticsApiImpl(statisticsApplicationService);
        when(statisticsApplicationService.getCampaignStatistics(any())).thenReturn(new CampaignStatisticsDTO());
        when(statisticsApplicationService.getAnnouncementReadStatistics(any())).thenReturn(new AnnouncementReadStatsDTO());
        when(statisticsApplicationService.getBannerExposureStatistics(any())).thenReturn(new BannerStatsDTO());
        statsApi.getCampaignStatistics(new GetCampaignStatisticsQuery());
        statsApi.getAnnouncementReadStatistics(new GetAnnouncementReadStatisticsQuery());
        statsApi.getBannerExposureStatistics(new GetBannerExposureStatisticsQuery());
    }
}
