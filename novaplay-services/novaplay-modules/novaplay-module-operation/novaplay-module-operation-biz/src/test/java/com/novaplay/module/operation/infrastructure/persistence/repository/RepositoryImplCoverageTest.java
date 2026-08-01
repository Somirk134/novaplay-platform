package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.novaplay.module.operation.domain.enums.*;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.*;
import com.novaplay.module.operation.infrastructure.persistence.mapper.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepositoryImplCoverageTest {
    @Mock private BannerMapper bannerMapper;
    @Mock private AnnouncementMapper announcementMapper;
    @Mock private AnnouncementReadMapper announcementReadMapper;
    @Mock private CampaignMapper campaignMapper;
    @Mock private CampaignRuleMapper campaignRuleMapper;
    @Mock private PrizeMapper prizeMapper;
    @Mock private RecommendSlotMapper recommendSlotMapper;
    @Mock private RecommendItemMapper recommendItemMapper;
    @Mock private HomeConfigurationMapper homeConfigurationMapper;
    @Mock private HomeModuleMapper homeModuleMapper;
    @Mock private StartupPageMapper startupPageMapper;
    @Mock private SensitiveWordMapper sensitiveWordMapper;
    @Mock private AppVersionMapper appVersionMapper;
    @Mock private OperationOutboxEventMapper outboxMapper;
    private BannerRepositoryImpl bannerRepository;
    private AnnouncementRepositoryImpl announcementRepository;
    private CampaignRepositoryImpl campaignRepository;
    private RecommendationSlotRepositoryImpl recommendationSlotRepository;
    private HomeConfigurationRepositoryImpl homeConfigurationRepository;
    private StartupPageRepositoryImpl startupPageRepository;
    private SensitiveWordRepositoryImpl sensitiveWordRepository;
    private AppVersionRepositoryImpl appVersionRepository;
    private OutboxRepositoryImpl outboxRepository;

    @org.junit.jupiter.api.BeforeEach
    void initRepos() {
        bannerRepository = new BannerRepositoryImpl(bannerMapper);
        announcementRepository = new AnnouncementRepositoryImpl(announcementMapper, announcementReadMapper);
        campaignRepository = new CampaignRepositoryImpl(campaignMapper, campaignRuleMapper, prizeMapper);
        recommendationSlotRepository = new RecommendationSlotRepositoryImpl(recommendSlotMapper, recommendItemMapper);
        homeConfigurationRepository = new HomeConfigurationRepositoryImpl(homeConfigurationMapper, homeModuleMapper);
        startupPageRepository = new StartupPageRepositoryImpl(startupPageMapper);
        sensitiveWordRepository = new SensitiveWordRepositoryImpl(sensitiveWordMapper);
        appVersionRepository = new AppVersionRepositoryImpl(appVersionMapper);
        outboxRepository = new OutboxRepositoryImpl(outboxMapper);
    }

    private LocalDateTime now = LocalDateTime.now();

    @Test void bannerRepository_allMethods() {
        BannerDO row = new BannerDO();
        row.setId(1L); row.setSlotCode("HOME"); row.setTitle("t"); row.setImageUrl("img");
        row.setLinkType("NONE"); row.setSortOrder(0); row.setStartAt(now.minusDays(1));
        row.setEndAt(now.plusDays(1)); row.setStatus(BannerStatus.OFFLINE.name());
        when(bannerMapper.selectById(1L)).thenReturn(row);
        assertThat(bannerRepository.findById(1L)).isPresent();
        when(bannerMapper.selectList(any())).thenReturn(List.of(row));
        assertThat(bannerRepository.findBySlot("HOME")).hasSize(1);
        assertThat(bannerRepository.findActiveBySlot("HOME")).hasSize(1);
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null, now.minusDays(1), now.plusDays(1), 0);
        bannerRepository.save(banner);
        verify(bannerMapper).insert(any(BannerDO.class));
        bannerRepository.update(banner);
        verify(bannerMapper).updateById(any(BannerDO.class));
        bannerRepository.deleteById(1L);
        verify(bannerMapper).deleteById(1L);
    }

    @Test void announcementRepository_allMethods() {
        AnnouncementDO row = new AnnouncementDO();
        row.setId(1L); row.setTitle("t"); row.setContent("c"); row.setCategory("SYSTEM");
        row.setStatus(AnnouncementStatus.PUBLISHED.name()); row.setPinned(false); row.setReadCount(0L);
        when(announcementMapper.selectById(1L)).thenReturn(row);
        assertThat(announcementRepository.findById(1L)).isPresent();
        when(announcementMapper.selectList(any())).thenReturn(List.of(row));
        assertThat(announcementRepository.findPublished("SYSTEM", 0, 10)).hasSize(1);
        when(announcementMapper.selectCount(any())).thenReturn(1L);
        assertThat(announcementRepository.countPublished("SYSTEM")).isEqualTo(1L);
        assertThat(announcementRepository.countPinned("SYSTEM")).isEqualTo(1L);
        Announcement ann = AnnouncementFactory.createDraft("t", "c", "SYSTEM", null);
        announcementRepository.save(ann);
        verify(announcementMapper).insert(any(AnnouncementDO.class));
        announcementRepository.update(ann);
        when(announcementReadMapper.selectCount(any())).thenReturn(0L);
        assertThat(announcementRepository.existsRead(1L, 9L)).isFalse();
        announcementRepository.saveRead(1L, 9L);
        verify(announcementReadMapper).insert(any(AnnouncementReadDO.class));
    }

    @Test void campaignRepository_allMethods() {
        CampaignDO row = new CampaignDO();
        row.setId(1L); row.setCampaignCode("C1"); row.setTitle("t"); row.setDescription("d");
        row.setCampaignType("CUSTOM"); row.setStatus(CampaignStatus.DRAFT.name());
        row.setStartAt(now.minusDays(1)); row.setEndAt(now.plusDays(1)); row.setParticipantCount(0L);
        when(campaignMapper.selectById(1L)).thenReturn(row);
        when(campaignRuleMapper.selectList(any())).thenReturn(List.of());
        when(prizeMapper.selectList(any())).thenReturn(List.of());
        assertThat(campaignRepository.findById(1L)).isPresent();
        when(campaignMapper.selectOne(any())).thenReturn(row);
        assertThat(campaignRepository.findByCode("C1")).isPresent();
        when(campaignMapper.selectCount(any())).thenReturn(1L);
        assertThat(campaignRepository.existsByCode("C1")).isTrue();
        when(campaignMapper.selectList(any())).thenReturn(List.of(row));
        assertThat(campaignRepository.findOnline(0, 10)).hasSize(1);
        assertThat(campaignRepository.countOnline()).isEqualTo(1L);
        Campaign c = CampaignFactory.create("C1", "t", "d", "CUSTOM", null, now.minusDays(1), now.plusDays(1));
        when(campaignMapper.insert(any(CampaignDO.class))).thenAnswer(inv -> {
            CampaignDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        when(campaignMapper.selectById(1L)).thenReturn(row);
        campaignRepository.save(c);
        verify(campaignMapper).insert(any(CampaignDO.class));
        campaignRepository.update(c);
        verify(campaignMapper).updateById(any(CampaignDO.class));
    }

    @Test void recommendationAndHomeRepositories() {
        RecommendSlotDO slotRow = new RecommendSlotDO();
        slotRow.setId(1L); slotRow.setSlotCode("HOME"); slotRow.setSlotName("home");
        slotRow.setStatus(RecommendSlotStatus.ENABLED.name());
        when(recommendSlotMapper.selectOne(any())).thenReturn(slotRow);
        when(recommendItemMapper.selectList(any())).thenReturn(List.of());
        assertThat(recommendationSlotRepository.findBySlotCode("HOME")).isPresent();
        when(recommendSlotMapper.selectById(1L)).thenReturn(slotRow);
        assertThat(recommendationSlotRepository.findById(1L)).isPresent();
        RecommendationSlot slot = RecommendationSlotFactory.create("HOME", "home");
        when(recommendSlotMapper.insert(any(RecommendSlotDO.class))).thenAnswer(inv -> {
            RecommendSlotDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        when(recommendSlotMapper.selectById(1L)).thenReturn(slotRow);
        recommendationSlotRepository.save(slot);
        recommendationSlotRepository.update(slot);

        HomeConfigurationDO homeRow = new HomeConfigurationDO();
        homeRow.setId(1L); homeRow.setChannel("APP"); homeRow.setConfigName("default");
        homeRow.setStatus(HomeConfigStatus.PUBLISHED.name());
        when(homeConfigurationMapper.selectOne(any())).thenReturn(homeRow);
        when(homeModuleMapper.selectList(any())).thenReturn(List.of());
        assertThat(homeConfigurationRepository.findPublishedByChannel("APP")).isPresent();
        when(homeConfigurationMapper.selectById(1L)).thenReturn(homeRow);
        assertThat(homeConfigurationRepository.findById(1L)).isPresent();
        HomeConfiguration config = HomeConfigurationFactory.createDraft("APP", "default");
        when(homeConfigurationMapper.insert(any(HomeConfigurationDO.class))).thenAnswer(inv -> {
            HomeConfigurationDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        when(homeConfigurationMapper.selectById(1L)).thenReturn(homeRow);
        homeConfigurationRepository.save(config);
        homeConfigurationRepository.update(config);
    }

    @Test void startupSensitiveVersionOutboxRepositories() {
        StartupPageDO spRow = new StartupPageDO();
        spRow.setId(1L); spRow.setPlatform("ANDROID"); spRow.setTitle("s"); spRow.setMediaUrl("m");
        spRow.setStatus("ONLINE"); spRow.setStartAt(now.minusDays(1)); spRow.setEndAt(now.plusDays(1));
        when(startupPageMapper.selectList(any())).thenReturn(List.of(spRow));
        assertThat(startupPageRepository.findActiveByPlatform("ANDROID")).hasSize(1);
        when(startupPageMapper.selectById(1L)).thenReturn(spRow);
        assertThat(startupPageRepository.findById(1L)).isPresent();
        StartupPage page = StartupPageFactory.create("ANDROID", "s", "m", "IMAGE", 3, 3,
                "NONE", null, now.minusDays(1), now.plusDays(1), 0);
        when(startupPageMapper.insert(any(StartupPageDO.class))).thenAnswer(inv -> {
            StartupPageDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        when(startupPageMapper.selectById(1L)).thenReturn(spRow);
        startupPageRepository.save(page);
        startupPageRepository.update(page);
        when(startupPageMapper.selectList(any())).thenReturn(List.of(spRow));
        assertThat(startupPageRepository.findAll()).hasSize(1);

        SensitiveWordDO swRow = new SensitiveWordDO();
        swRow.setId(1L); swRow.setWord("bad"); swRow.setWordNormalized("bad");
        swRow.setCategory("DEFAULT"); swRow.setStatus(SensitiveWordStatus.ENABLED.name());
        when(sensitiveWordMapper.selectById(1L)).thenReturn(swRow);
        assertThat(sensitiveWordRepository.findById(1L)).isPresent();
        when(sensitiveWordMapper.selectOne(any())).thenReturn(swRow);
        assertThat(sensitiveWordRepository.findByNormalized("bad", "DEFAULT")).isPresent();
        when(sensitiveWordMapper.selectList(any())).thenReturn(List.of(swRow));
        assertThat(sensitiveWordRepository.findEnabled()).hasSize(1);
        SensitiveWord word = SensitiveWordFactory.create("bad", "DEFAULT", "HIGH");
        sensitiveWordRepository.save(word);
        sensitiveWordRepository.update(word);
        sensitiveWordRepository.deleteById(1L);
        sensitiveWordRepository.saveBatch(List.of(word));

        AppVersionDO verRow = new AppVersionDO();
        verRow.setId(1L); verRow.setPlatform("ANDROID"); verRow.setVersionName("1.0");
        verRow.setVersionCode(100); verRow.setReleaseChannel("FULL");
        verRow.setStatus(AppVersionStatus.RELEASED.name());
        when(appVersionMapper.selectById(1L)).thenReturn(verRow);
        assertThat(appVersionRepository.findById(1L)).isPresent();
        when(appVersionMapper.selectOne(any())).thenReturn(verRow);
        assertThat(appVersionRepository.findLatestEffective("ANDROID")).isPresent();
        when(appVersionMapper.selectCount(any())).thenReturn(0L);
        assertThat(appVersionRepository.existsByPlatformAndCode("ANDROID", 100)).isFalse();
        when(appVersionMapper.selectList(any())).thenReturn(List.of(verRow));
        assertThat(appVersionRepository.findByPlatform("ANDROID")).hasSize(1);
        AppVersion version = AppVersionFactory.create("ANDROID", "1.0", 100, "FULL", false, 1, "http://d", 0, "n");
        when(appVersionMapper.insert(any(AppVersionDO.class))).thenAnswer(inv -> {
            AppVersionDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        appVersionRepository.save(version);
        appVersionRepository.update(version);

        OperationOutboxEvent event = OperationOutboxEvent.builder().eventId("e1").eventType("BannerChanged")
                .routingKey("operation.banner.changed").payloadJson("{}").status(OutboxStatus.PENDING)
                .retryCount(0).nextRetryAt(now).build();
        OperationOutboxEventDO outboxRow = new OperationOutboxEventDO();
        outboxRow.setId(1L); outboxRow.setEventId("e1"); outboxRow.setStatus(OutboxStatus.PENDING.name());
        when(outboxMapper.selectList(any())).thenReturn(List.of(outboxRow));
        assertThat(outboxRepository.findPending(now, 10)).hasSize(1);
        outboxRepository.save(event);
        outboxRepository.update(event);
    }
}
