package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.repository.*;
import com.novaplay.module.operation.domain.service.HomeConfigurationDomainService;
import org.junit.jupiter.api.BeforeEach;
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
class OperationQueryApplicationServiceFullTest {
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

    @BeforeEach
    void setUp() {
        service = new OperationQueryApplicationService(bannerRepository, announcementRepository,
                campaignRepository, recommendationSlotRepository, homeConfigurationRepository,
                startupPageRepository, appVersionRepository, sensitiveWordRepository,
                cacheGateway, homeConfigurationDomainService);
    }

    @Test void allQueryMethods() {
        LocalDateTime now = LocalDateTime.now();
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null, now.minusDays(1), now.plusDays(1), 0);
        when(cacheGateway.getBanners("HOME")).thenReturn(Optional.of(List.of(banner)));
        ListActiveBannersQuery bq = new ListActiveBannersQuery(); bq.setSlot("HOME");
        assertThat(service.listActiveBanners(bq)).hasSize(1);

        Announcement ann = AnnouncementFactory.createDraft("t", "c", "SYSTEM", null);
        ann.publish(now);
        when(announcementRepository.findPublished(null, 0, 20)).thenReturn(List.of(
                Announcement.builder().id(1L).title("t").content("c").category("SYSTEM")
                        .status(ann.getStatus()).pinned(false).pinOrder(0).readCount(0).deleted(false).build()));
        when(announcementRepository.countPublished(null)).thenReturn(1L);
        ListAnnouncementsQuery aq = new ListAnnouncementsQuery();
        assertThat(service.listAnnouncements(aq).getTotal()).isEqualTo(1L);

        when(announcementRepository.findById(1L)).thenReturn(Optional.of(
                Announcement.builder().id(1L).title("t").content("c").category("SYSTEM")
                        .status(ann.getStatus()).pinned(false).pinOrder(0).readCount(0).deleted(false).build()));
        GetAnnouncementQuery gaq = new GetAnnouncementQuery(); gaq.setAnnouncementId(1L);
        assertThat(service.getAnnouncement(gaq).getTitle()).isEqualTo("t");

        Campaign campaign = CampaignFactory.create("C1", "t", "d", "CUSTOM", null, now.minusDays(1), now.plusDays(1));
        when(cacheGateway.getCampaign("C1")).thenReturn(Optional.empty());
        when(campaignRepository.findByCode("C1")).thenReturn(Optional.of(
                Campaign.builder().id(1L).campaignCode("C1").title("t").description("d")
                        .campaignType(campaign.getCampaignType()).timeWindow(campaign.getTimeWindow())
                        .status(campaign.getStatus()).participantCount(0).rules(List.of()).prizes(List.of()).deleted(false).build()));
        GetCampaignQuery gcq = new GetCampaignQuery(); gcq.setCampaignCode("C1");
        assertThat(service.getCampaign(gcq).getCampaignCode()).isEqualTo("C1");

        when(campaignRepository.findOnline(0, 20)).thenReturn(List.of(
                Campaign.builder().id(1L).campaignCode("C1").title("t").description("d")
                        .campaignType(campaign.getCampaignType()).timeWindow(campaign.getTimeWindow())
                        .status(campaign.getStatus()).participantCount(0).rules(List.of()).prizes(List.of()).deleted(false).build()));
        when(campaignRepository.countOnline()).thenReturn(1L);
        assertThat(service.listOnlineCampaigns(new ListOnlineCampaignsQuery()).getTotal()).isEqualTo(1L);

        RecommendationSlot slot = RecommendationSlotFactory.create("HOT", "hot");
        when(cacheGateway.getRecommendSlot("HOT")).thenReturn(Optional.of(slot));
        GetRecommendSlotQuery rq = new GetRecommendSlotQuery(); rq.setSlotCode("HOT");
        assertThat(service.getRecommendSlot(rq).getSlotCode()).isEqualTo("HOT");

        HomeConfiguration home = HomeConfigurationFactory.createDraft("APP", "default");
        home.publish(now);
        when(cacheGateway.getHome("APP")).thenReturn(Optional.empty());
        when(homeConfigurationDomainService.requirePublished("APP")).thenReturn(
                HomeConfiguration.builder().id(1L).channel("APP").configName("default")
                        .status(home.getStatus()).modules(List.of()).deleted(false).build());
        GetHomeConfigurationQuery hq = new GetHomeConfigurationQuery();
        assertThat(service.getHomeConfiguration(hq).getChannel()).isEqualTo("APP");

        StartupPage page = StartupPageFactory.create("ANDROID", "s", "m", "IMAGE", 3, 3,
                "NONE", null, now.minusDays(1), now.plusDays(1), 0);
        when(cacheGateway.getStartup("ANDROID")).thenReturn(Optional.of(List.of(page)));
        GetStartupPageQuery spq = new GetStartupPageQuery(); spq.setPlatform("ANDROID");
        assertThat(service.getStartupPage(spq).getTitle()).isEqualTo("s");

        when(cacheGateway.getStartup("IOS")).thenReturn(Optional.empty());
        when(startupPageRepository.findActiveByPlatform("IOS")).thenReturn(List.of());
        GetStartupPageQuery emptySp = new GetStartupPageQuery(); emptySp.setPlatform("IOS");
        assertThat(service.getStartupPage(emptySp)).isNull();

        AppVersion version = AppVersionFactory.create("ANDROID", "2.0", 200, "FULL", true, 100, "http://d", 0, "n");
        when(cacheGateway.getVersion("ANDROID")).thenReturn(Optional.of(version));
        CheckAppVersionQuery vq = new CheckAppVersionQuery();
        vq.setPlatform("ANDROID"); vq.setCurrentVersionCode(100);
        assertThat(service.checkAppVersion(vq).getNeedUpdate()).isTrue();

        when(cacheGateway.getVersion("WINDOWS")).thenReturn(Optional.empty());
        when(appVersionRepository.findLatestEffective("WINDOWS")).thenReturn(Optional.empty());
        CheckAppVersionQuery noVer = new CheckAppVersionQuery(); noVer.setPlatform("WINDOWS");
        assertThat(service.checkAppVersion(noVer).getNeedUpdate()).isFalse();

        SensitiveWord word = SensitiveWordFactory.create("bad", "DEFAULT", "HIGH");
        when(cacheGateway.getSensitiveDict()).thenReturn(Optional.of(List.of(word)));
        MatchSensitiveWordsQuery mq = new MatchSensitiveWordsQuery(); mq.setText("bad word");
        assertThat(service.matchSensitiveWords(mq).getMatched()).isTrue();

        when(cacheGateway.getSensitiveDict()).thenReturn(Optional.empty());
        when(sensitiveWordRepository.findEnabled()).thenReturn(List.of(word));
        assertThat(service.matchSensitiveWords(mq).getMatched()).isTrue();
    }
}
