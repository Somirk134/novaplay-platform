package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import com.novaplay.module.operation.domain.repository.*;
import com.novaplay.module.operation.domain.service.*;
import com.novaplay.module.operation.infrastructure.mq.OperationInboundConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ApplicationServicesCoverageTest {
    @Mock private BannerRepository bannerRepository;
    @Mock private AnnouncementRepository announcementRepository;
    @Mock private CampaignRepository campaignRepository;
    @Mock private RecommendationSlotRepository recommendationSlotRepository;
    @Mock private HomeConfigurationRepository homeConfigurationRepository;
    @Mock private StartupPageRepository startupPageRepository;
    @Mock private AppVersionRepository appVersionRepository;
    @Mock private SensitiveWordRepository sensitiveWordRepository;
    @Mock private OutboxRepository outboxRepository;
    @Mock private OperationCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));
    private OutboxApplicationService outboxService;
    private BannerDomainService bannerDomainService;
    private AnnouncementDomainService announcementDomainService;
    private CampaignDomainService campaignDomainService;
    private RecommendationSlotDomainService recommendationSlotDomainService;
    private HomeConfigurationDomainService homeConfigurationDomainService;
    private SensitiveWordDomainService sensitiveWordDomainService;
    private AppVersionDomainService appVersionDomainService;

    @BeforeEach
    void setUp() {
        outboxService = new OutboxApplicationService(outboxRepository);
        bannerDomainService = new BannerDomainService(bannerRepository);
        announcementDomainService = new AnnouncementDomainService(announcementRepository);
        campaignDomainService = new CampaignDomainService(campaignRepository);
        recommendationSlotDomainService = new RecommendationSlotDomainService(recommendationSlotRepository);
        homeConfigurationDomainService = new HomeConfigurationDomainService(homeConfigurationRepository);
        sensitiveWordDomainService = new SensitiveWordDomainService(sensitiveWordRepository);
        appVersionDomainService = new AppVersionDomainService(appVersionRepository);
        when(outboxRepository.save(any())).thenAnswer(inv -> {
            OperationOutboxEvent e = inv.getArgument(0);
            return OperationOutboxEvent.builder().id(1L).eventId(e.getEventId())
                    .eventType(e.getEventType()).routingKey(e.getRoutingKey())
                    .payloadJson(e.getPayloadJson()).status(e.getStatus())
                    .retryCount(e.getRetryCount()).nextRetryAt(e.getNextRetryAt()).build();
        });
    }

    private Banner onlineBanner(Long id) {
        Banner b = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now(clock).minusDays(1), LocalDateTime.now(clock).plusDays(1), 0);
        return Banner.builder().id(id).slotCode(b.getSlotCode()).title(b.getTitle())
                .imageUrl(b.getImageUrl()).linkTarget(b.getLinkTarget()).sortOrder(b.getSortOrder())
                .timeWindow(b.getTimeWindow()).status(BannerStatus.OFFLINE).deleted(false).build();
    }

    @Test void bannerApplicationService_allOps() {
        BannerApplicationService svc = new BannerApplicationService(bannerRepository, bannerDomainService,
                cacheGateway, outboxService, eventPublisher);
        CreateBannerCommand create = new CreateBannerCommand();
        create.setSlotCode("HOME"); create.setTitle("t"); create.setImageUrl("img");
        TimeWindowDTO tw = new TimeWindowDTO();
        tw.setStartAt(LocalDateTime.now(clock).minusDays(1));
        tw.setEndAt(LocalDateTime.now(clock).plusDays(1));
        create.setTimeWindow(tw);
        when(bannerRepository.save(any())).thenAnswer(inv -> {
            Banner b = inv.getArgument(0);
            return Banner.builder().id(1L).slotCode(b.getSlotCode()).title(b.getTitle())
                    .imageUrl(b.getImageUrl()).linkTarget(b.getLinkTarget()).sortOrder(b.getSortOrder())
                    .timeWindow(b.getTimeWindow()).status(b.getStatus()).deleted(false).build();
        });
        assertThat(svc.create(create)).isEqualTo(1L);

        Banner banner = onlineBanner(1L);
        when(bannerRepository.findById(1L)).thenReturn(Optional.of(banner));
        UpdateBannerCommand update = new UpdateBannerCommand();
        update.setBannerId(1L); update.setTitle("t2"); update.setImageUrl("img2");
        svc.update(update);

        PublishBannerCommand pub = new PublishBannerCommand(); pub.setBannerId(1L);
        svc.publish(pub);
        UnpublishBannerCommand unpub = new UnpublishBannerCommand(); unpub.setBannerId(1L);
        svc.unpublish(unpub);

        Banner b2 = onlineBanner(2L);
        when(bannerRepository.findBySlot("HOME")).thenReturn(List.of(banner, b2));
        ReorderBannerCommand reorder = new ReorderBannerCommand();
        reorder.setSlotCode("HOME"); reorder.setOrderedIds(List.of(2L, 1L));
        svc.reorder(reorder);
        verify(cacheGateway, atLeastOnce()).evictBanner("HOME");
    }

    @Test void announcementApplicationService_allOps() {
        AnnouncementApplicationService svc = new AnnouncementApplicationService(
                announcementRepository, announcementDomainService, cacheGateway, outboxService, eventPublisher, clock);
        PublishAnnouncementCommand pub = new PublishAnnouncementCommand();
        pub.setTitle("t"); pub.setContent("c"); pub.setCategory("SYSTEM"); pub.setPinned(true);
        when(announcementRepository.countPinned("SYSTEM")).thenReturn(0L);
        when(announcementRepository.save(any())).thenAnswer(inv -> {
            Announcement a = inv.getArgument(0);
            return Announcement.builder().id(10L).title(a.getTitle()).content(a.getContent())
                    .category(a.getCategory()).status(a.getStatus()).pinned(a.isPinned())
                    .pinOrder(a.getPinOrder()).readCount(0).deleted(false).build();
        });
        assertThat(svc.publish(pub)).isEqualTo(10L);

        Announcement ann = AnnouncementFactory.createDraft("t", "c", "SYSTEM", null);
        ann.publish(LocalDateTime.now(clock));
        when(announcementRepository.findById(10L)).thenReturn(Optional.of(
                Announcement.builder().id(10L).title("t").content("c").category("SYSTEM")
                        .status(ann.getStatus()).pinned(false).pinOrder(0).readCount(0).deleted(false).build()));
        WithdrawAnnouncementCommand withdraw = new WithdrawAnnouncementCommand(); withdraw.setAnnouncementId(10L);
        svc.withdraw(withdraw);

        PinAnnouncementCommand pin = new PinAnnouncementCommand();
        pin.setAnnouncementId(10L); pin.setPinned(true);
        when(announcementRepository.countPinned("SYSTEM")).thenReturn(0L);
        svc.pin(pin);

        when(announcementRepository.existsRead(10L, 99L)).thenReturn(false);
        RecordAnnouncementReadCommand read = new RecordAnnouncementReadCommand();
        read.setAnnouncementId(10L); read.setUserId(99L);
        svc.recordRead(read);
        verify(announcementRepository).saveRead(10L, 99L);
    }

    @Test void campaignApplicationService_allOps() {
        CampaignApplicationService svc = new CampaignApplicationService(
                campaignRepository, campaignDomainService, cacheGateway, outboxService, eventPublisher);
        when(campaignRepository.existsByCode("C1")).thenReturn(false);
        CreateCampaignCommand create = new CreateCampaignCommand();
        create.setCampaignCode("C1"); create.setTitle("t"); create.setDescription("d");
        TimeWindowDTO tw = new TimeWindowDTO();
        tw.setStartAt(LocalDateTime.now(clock).minusDays(1));
        tw.setEndAt(LocalDateTime.now(clock).plusDays(1));
        create.setTimeWindow(tw);
        CampaignRuleDTO rule = new CampaignRuleDTO();
        rule.setRuleCode("R1"); rule.setRuleType("JOIN"); rule.setRuleExprJson("{}");
        create.setRules(List.of(rule));
        PrizeDTO prize = new PrizeDTO();
        prize.setPrizeCode("P1"); prize.setPrizeName("n"); prize.setPrizeType("POINT");
        create.setPrizes(List.of(prize));
        when(campaignRepository.save(any())).thenAnswer(inv -> {
            Campaign c = inv.getArgument(0);
            return Campaign.builder().id(5L).campaignCode(c.getCampaignCode()).title(c.getTitle())
                    .description(c.getDescription()).campaignType(c.getCampaignType())
                    .timeWindow(c.getTimeWindow()).status(c.getStatus()).participantCount(0)
                    .rules(c.getRules()).prizes(c.getPrizes()).deleted(false).build();
        });
        assertThat(svc.create(create)).isEqualTo(5L);

        when(campaignRepository.existsByCode("C1")).thenReturn(true);
        assertThatThrownBy(() -> svc.create(create)).isInstanceOf(BusinessException.class);

        Campaign campaign = CampaignFactory.create("C1", "t", "d", "CUSTOM", null,
                LocalDateTime.now(clock).minusDays(1), LocalDateTime.now(clock).plusDays(1));
        when(campaignRepository.findById(5L)).thenReturn(Optional.of(
                Campaign.builder().id(5L).campaignCode("C1").title("t").description("d")
                        .campaignType(campaign.getCampaignType()).timeWindow(campaign.getTimeWindow())
                        .status(campaign.getStatus()).participantCount(0)
                        .rules(List.of()).prizes(List.of()).deleted(false).build()));
        OnlineCampaignCommand online = new OnlineCampaignCommand(); online.setCampaignId(5L);
        svc.online(online);
        OfflineCampaignCommand offline = new OfflineCampaignCommand(); offline.setCampaignId(5L);
        svc.offline(offline);
        svc.recordParticipation(5L, 9L, "ORDER", LocalDateTime.now(clock));
    }

    @Test void recommendationHomeSensitiveVersionServices() {
        RecommendationApplicationService recSvc = new RecommendationApplicationService(
                recommendationSlotRepository, recommendationSlotDomainService, cacheGateway, outboxService, eventPublisher);
        when(recommendationSlotRepository.findBySlotCode("HOT")).thenReturn(Optional.of(
                RecommendationSlot.builder().id(1L).slotCode("HOT").slotName("HOT")
                        .status(com.novaplay.module.operation.domain.enums.RecommendSlotStatus.ENABLED)
                        .items(new java.util.ArrayList<>()).deleted(false).build()));
        UpsertRecommendItemsCommand upsert = new UpsertRecommendItemsCommand();
        upsert.setSlotCode("HOT");
        RecommendItemUpsertDTO item = new RecommendItemUpsertDTO();
        item.setTargetType("GAME"); item.setTargetId(1L); item.setTitle("g"); item.setStatus("ONLINE");
        upsert.setItems(List.of(item));
        recSvc.upsertItems(upsert);

        HomeConfigurationApplicationService homeSvc = new HomeConfigurationApplicationService(
                homeConfigurationRepository, cacheGateway, outboxService, eventPublisher, clock);
        PublishHomeConfigurationCommand homeCmd = new PublishHomeConfigurationCommand();
        homeCmd.setChannel("APP"); homeCmd.setConfigName("default");
        HomeModuleDTO mod = new HomeModuleDTO();
        mod.setModuleCode("M1"); mod.setModuleType("BANNER"); mod.setVisible(true);
        homeCmd.setModules(List.of(mod));
        when(homeConfigurationRepository.save(any())).thenAnswer(inv -> {
            HomeConfiguration c = inv.getArgument(0);
            return HomeConfiguration.builder().id(3L).channel(c.getChannel()).configName(c.getConfigName())
                    .status(c.getStatus()).modules(c.getModules()).deleted(false).build();
        });
        assertThat(homeSvc.publish(homeCmd)).isEqualTo(3L);

        SensitiveWordApplicationService swSvc = new SensitiveWordApplicationService(
                sensitiveWordRepository, sensitiveWordDomainService, cacheGateway, eventPublisher);
        ImportSensitiveWordsCommand importCmd = new ImportSensitiveWordsCommand();
        importCmd.setWords(List.of("bad", "worse"));
        importCmd.setCategory("DEFAULT"); importCmd.setLevel("HIGH");
        when(sensitiveWordRepository.findByNormalized(anyString(), anyString())).thenReturn(Optional.empty());
        ImportResultDTO result = swSvc.importWords(importCmd);
        assertThat(result.getSuccessCount()).isEqualTo(2);
        assertThat(swSvc.importWords(new ImportSensitiveWordsCommand()).getSuccessCount()).isZero();

        AppVersionApplicationService verSvc = new AppVersionApplicationService(
                appVersionRepository, appVersionDomainService, cacheGateway, outboxService, eventPublisher, clock);
        when(appVersionRepository.existsByPlatformAndCode("ANDROID", 100)).thenReturn(false);
        CreateAppVersionCommand verCmd = new CreateAppVersionCommand();
        verCmd.setPlatform("ANDROID"); verCmd.setVersionName("1.0"); verCmd.setVersionCode(100);
        verCmd.setReleaseChannel("FULL"); verCmd.setDownloadUrl("http://d");
        when(appVersionRepository.save(any())).thenAnswer(inv -> {
            AppVersion v = inv.getArgument(0);
            return AppVersion.builder().id(7L).platform(v.getPlatform()).versionName(v.getVersionName())
                    .versionCode(v.getVersionCode()).releaseChannel(v.getReleaseChannel())
                    .forceUpdate(v.isForceUpdate()).status(v.getStatus()).deleted(false).build();
        });
        assertThat(verSvc.create(verCmd)).isEqualTo(7L);

        AppVersion version = AppVersionFactory.create("ANDROID", "1.0", 100, "FULL", false, 1, "http://d", 0, "n");
        when(appVersionRepository.findById(7L)).thenReturn(Optional.of(version));
        GrayReleaseVersionCommand gray = new GrayReleaseVersionCommand(); gray.setVersionId(7L); gray.setGrayRatio(10);
        verSvc.grayRelease(gray);
        FullReleaseVersionCommand full = new FullReleaseVersionCommand(); full.setVersionId(7L);
        verSvc.fullRelease(full);
    }

    @Test void operationFacadeAndInboundAndStatistics() {
        BannerApplicationService bannerSvc = mock(BannerApplicationService.class);
        AnnouncementApplicationService annSvc = mock(AnnouncementApplicationService.class);
        CampaignApplicationService campSvc = mock(CampaignApplicationService.class);
        RecommendationApplicationService recSvc = mock(RecommendationApplicationService.class);
        HomeConfigurationApplicationService homeSvc = mock(HomeConfigurationApplicationService.class);
        SensitiveWordApplicationService swSvc = mock(SensitiveWordApplicationService.class);
        AppVersionApplicationService verSvc = mock(AppVersionApplicationService.class);
        OperationApplicationService facade = new OperationApplicationService(bannerSvc, annSvc, campSvc,
                recSvc, homeSvc, swSvc, verSvc);
        CreateBannerCommand bc = new CreateBannerCommand();
        facade.createBanner(bc);
        verify(bannerSvc).create(bc);
        facade.updateBanner(new UpdateBannerCommand());
        facade.publishBanner(new PublishBannerCommand());
        facade.unpublishBanner(new UnpublishBannerCommand());
        facade.reorderBanners(new ReorderBannerCommand());
        facade.publishAnnouncement(new PublishAnnouncementCommand());
        facade.withdrawAnnouncement(new WithdrawAnnouncementCommand());
        facade.pinAnnouncement(new PinAnnouncementCommand());
        facade.recordAnnouncementRead(new RecordAnnouncementReadCommand());
        facade.createCampaign(new CreateCampaignCommand());
        facade.onlineCampaign(new OnlineCampaignCommand());
        facade.offlineCampaign(new OfflineCampaignCommand());
        facade.upsertRecommendItems(new UpsertRecommendItemsCommand());
        facade.publishHomeConfiguration(new PublishHomeConfigurationCommand());
        facade.importSensitiveWords(new ImportSensitiveWordsCommand());
        facade.createAppVersion(new CreateAppVersionCommand());
        facade.grayReleaseVersion(new GrayReleaseVersionCommand());
        facade.fullReleaseVersion(new FullReleaseVersionCommand());

        CampaignApplicationService realCampSvc = new CampaignApplicationService(
                campaignRepository, campaignDomainService, cacheGateway, outboxService, eventPublisher);
        OperationInboundApplicationService inbound = new OperationInboundApplicationService(
                cacheGateway, campaignRepository, realCampSvc);
        when(cacheGateway.tryMarkMqProcessed("e1")).thenReturn(true);
        OperationInboundConsumer.Payload payload = new OperationInboundConsumer.Payload();
        payload.setCampaignId(5L); payload.setUserId(9L);
        Campaign c = CampaignFactory.create("C1", "t", "d", "CUSTOM", null,
                LocalDateTime.now(clock).minusDays(1), LocalDateTime.now(clock).plusDays(1));
        when(campaignRepository.findById(5L)).thenReturn(Optional.of(
                Campaign.builder().id(5L).campaignCode("C1").title("t").description("d")
                        .campaignType(c.getCampaignType()).timeWindow(c.getTimeWindow())
                        .status(c.getStatus()).participantCount(0).rules(List.of()).prizes(List.of()).deleted(false).build()));
        inbound.handleInbound("order.completed", "e1", payload);
        inbound.handleInbound("payment.success", "e2", payload);
        when(cacheGateway.tryMarkMqProcessed("e2")).thenReturn(false);
        inbound.handleInbound("payment.success", "e2", payload);
        inbound.handleInbound("governance.review.approved", "e3", payload);
        inbound.handleInbound("search.hot.updated", "e4", payload);
        inbound.handleInbound("unknown", "e5", payload);
        inbound.handleInbound(null, "e6", payload);

        OperationStatisticsApplicationService stats = new OperationStatisticsApplicationService(
                campaignRepository, campaignDomainService, announcementRepository, announcementDomainService);
        Campaign campaign = CampaignFactory.create("C1", "t", "d", "CUSTOM", null,
                LocalDateTime.now(clock).minusDays(1), LocalDateTime.now(clock).plusDays(1));
        when(campaignRepository.findById(5L)).thenReturn(Optional.of(
                Campaign.builder().id(5L).campaignCode("C1").title("t").description("d")
                        .campaignType(campaign.getCampaignType()).timeWindow(campaign.getTimeWindow())
                        .status(campaign.getStatus()).participantCount(3).rules(List.of()).prizes(List.of()).deleted(false).build()));
        GetCampaignStatisticsQuery csq = new GetCampaignStatisticsQuery(); csq.setCampaignId(5L);
        assertThat(stats.getCampaignStatistics(csq).getParticipantCount()).isEqualTo(3L);

        Announcement ann = AnnouncementFactory.createDraft("t", "c", "SYSTEM", null);
        ann.publish(LocalDateTime.now(clock));
        when(announcementRepository.findById(10L)).thenReturn(Optional.of(
                Announcement.builder().id(10L).title("t").content("c").category("SYSTEM")
                        .status(ann.getStatus()).pinned(false).pinOrder(0).readCount(5).deleted(false).build()));
        GetAnnouncementReadStatisticsQuery arq = new GetAnnouncementReadStatisticsQuery(); arq.setAnnouncementId(10L);
        assertThat(stats.getAnnouncementReadStatistics(arq).getReadCount()).isEqualTo(5);

        GetBannerExposureStatisticsQuery bq = new GetBannerExposureStatisticsQuery(); bq.setBannerId(1L);
        assertThat(stats.getBannerExposureStatistics(bq).getExposureCount()).isZero();
    }
}
