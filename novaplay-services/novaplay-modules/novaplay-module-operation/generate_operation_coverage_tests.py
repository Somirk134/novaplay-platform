#!/usr/bin/env python3
# -*- coding: utf-8 -*-
from __future__ import annotations
from pathlib import Path
import textwrap

TEST = Path(__file__).parent / "novaplay-module-operation-biz/src/test/java/com/novaplay/module/operation"


def w(rel: str, body: str) -> None:
    path = TEST / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(textwrap.dedent(body).lstrip(), encoding="utf-8")
    print("wrote", rel)


w(
    "domain/model/DomainAggregatesCoverageTest.java",
    """
    package com.novaplay.module.operation.domain.model;

    import com.novaplay.common.exception.BusinessException;
    import com.novaplay.module.operation.domain.enums.*;
    import com.novaplay.module.operation.domain.model.vo.*;
    import org.junit.jupiter.api.Test;
    import java.time.LocalDateTime;
    import java.util.ArrayList;
    import java.util.List;
    import static org.junit.jupiter.api.Assertions.*;

    class DomainAggregatesCoverageTest {
        private final LocalDateTime start = LocalDateTime.now().minusDays(1);
        private final LocalDateTime end = LocalDateTime.now().plusDays(1);

        @Test void bannerLifecycle() {
            Banner b = BannerFactory.create("HOME", "t", "img", "URL", "https://x", start, end, 1);
            assertFalse(b.isActive(LocalDateTime.now()));
            b.publish();
            assertTrue(b.isActive(LocalDateTime.now()));
            b.update("t2", "img2", LinkTarget.of("PAGE", "/p"), TimeWindow.of(start, end), SortOrder.of(2));
            assertEquals("t2", b.getTitle());
            b.unpublish();
            b.markDeleted();
            assertTrue(b.isDeleted());
            Banner online = BannerFactory.create("HOME", "t", "img", "NONE", null, start, end, 0);
            online.publish();
            assertThrows(BusinessException.class, online::publish);
            online.unpublish();
            assertThrows(BusinessException.class, online::unpublish);
            assertThrows(BusinessException.class, () -> LinkTarget.of("URL", " "));
        }

        @Test void announcementLifecycle() {
            Announcement a = AnnouncementFactory.createDraft("title", "body", "SYSTEM", "cover");
            a.publish(LocalDateTime.now());
            a.pin(true, 1);
            a.pin(false, 0);
            a.recordRead();
            a.withdraw(LocalDateTime.now());
            assertThrows(BusinessException.class, () -> a.publish(LocalDateTime.now()));
            Announcement d = Announcement.draft("t", "c", null, null);
            assertThrows(BusinessException.class, () -> d.withdraw(LocalDateTime.now()));
            d.markDeleted();
        }

        @Test void campaignLifecycleAndStock() {
            Campaign c = CampaignFactory.create("C1", "t", "d", "CUSTOM", null, start, end);
            c.addRule(CampaignRule.builder().ruleCode("R1").ruleType("JOIN").ruleExprJson("{}").sortOrder(0).status("ENABLED").build());
            PrizeStock stock = PrizeStock.builder().totalStock(10).remainStock(10).lockedStock(0).build();
            c.addPrize(Prize.builder().prizeCode("P1").prizeName("n").prizeType("POINT").sortOrder(0).status("ENABLED").stock(stock).build());
            c.online();
            c.join(9L, "APP", LocalDateTime.now());
            c.join(9L, "APP", LocalDateTime.now());
            assertEquals(1L, c.getParticipantCount());
            c.offline();
            c.cancel();
            assertThrows(BusinessException.class, c::online);
            Campaign c2 = CampaignFactory.create("C2", "t", "d", null, "cover", start, end);
            assertThrows(BusinessException.class, c2::offline);
            stock.deduct(1);
            assertThrows(BusinessException.class, () -> stock.deduct(100));
        }

        @Test void recommendationHomeStartupVersionSensitiveOutbox() {
            RecommendationSlot slot = RecommendationSlotFactory.create("HOME", "home");
            slot.replaceItems(List.of(RecommendItem.builder()
                    .targetRef(TargetRef.builder().targetType("GAME").targetId(1L).build())
                    .title("g").sortOrder(0).status("ONLINE")
                    .timeWindow(TimeWindow.of(start, end)).build()));
            HomeConfiguration home = HomeConfigurationFactory.createDraft("APP", "default");
            home.setModules(new ArrayList<>(List.of(HomeModule.builder().moduleCode("M1").moduleType("BANNER").sortOrder(0).visible(true).build())));
            home.publish(LocalDateTime.now());
            StartupPage sp = StartupPage.builder().platform("ANDROID").title("s").mediaUrl("m").mediaType("IMAGE")
                    .displaySeconds(3).skipSeconds(3).linkTarget(LinkTarget.of("NONE", null))
                    .timeWindow(TimeWindow.of(start, end)).status("ONLINE").sortOrder(0).deleted(false).build();
            assertTrue(sp.isActive(LocalDateTime.now()));
            AppVersion v = AppVersionFactory.create("ANDROID", "1.0.0", 100, "FULL", true, 1, "http://d", 0, "notes");
            v.grayRelease(10, LocalDateTime.now());
            v.fullRelease(LocalDateTime.now());
            assertTrue(v.needsUpdate(1));
            SensitiveWord word = SensitiveWordFactory.create("bad", null, null);
            word.disable();
            word.enable();
            OperationOutboxEvent e = OperationOutboxEvent.builder().eventId("e1").eventType("BannerChanged")
                    .routingKey("operation.banner.changed").payloadJson("{}").status(OutboxStatus.PENDING).retryCount(0).build();
            e.markSent(LocalDateTime.now());
            e.markFailed("err", LocalDateTime.now().plusMinutes(1));
            e.resetPending(LocalDateTime.now().plusMinutes(2));
            assertEquals(OutboxStatus.PENDING, e.getStatus());
            assertEquals(0, SortOrder.of(null).getValue());
            assertEquals(BannerStatus.OFFLINE, BannerStatus.from(null));
            assertEquals(AnnouncementStatus.DRAFT, AnnouncementStatus.from(null));
            assertEquals(CampaignType.CUSTOM, CampaignType.from(null));
            assertEquals(CampaignStatus.DRAFT, CampaignStatus.from(null));
            for (OperationErrorCode code : OperationErrorCode.values()) {
                assertNotNull(code.getMessage());
            }
        }
    }
    """,
)

w(
    "domain/service/DomainServicesCoverageTest.java",
    """
    package com.novaplay.module.operation.domain.service;

    import com.novaplay.common.exception.BusinessException;
    import com.novaplay.module.operation.domain.enums.*;
    import com.novaplay.module.operation.domain.model.*;
    import com.novaplay.module.operation.domain.model.vo.TimeWindow;
    import com.novaplay.module.operation.domain.repository.*;
    import org.junit.jupiter.api.Test;
    import org.junit.jupiter.api.extension.ExtendWith;
    import org.mockito.Mock;
    import org.mockito.junit.jupiter.MockitoExtension;
    import java.time.LocalDateTime;
    import java.util.Optional;
    import static org.junit.jupiter.api.Assertions.*;
    import static org.mockito.Mockito.*;

    @ExtendWith(MockitoExtension.class)
    class DomainServicesCoverageTest {
        @Mock BannerRepository bannerRepository;
        @Mock AnnouncementRepository announcementRepository;
        @Mock CampaignRepository campaignRepository;
        @Mock RecommendationSlotRepository recommendationSlotRepository;
        @Mock HomeConfigurationRepository homeConfigurationRepository;
        @Mock SensitiveWordRepository sensitiveWordRepository;
        @Mock AppVersionRepository appVersionRepository;

        @Test void requireMethods() {
            when(bannerRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new BannerDomainService(bannerRepository).require(1L));
            Banner b = Banner.create("HOME", "t", "i", null, TimeWindow.of(LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1)), null);
            when(bannerRepository.findById(2L)).thenReturn(Optional.of(b));
            assertSame(b, new BannerDomainService(bannerRepository).require(2L));

            when(announcementRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new AnnouncementDomainService(announcementRepository).require(1L));
            when(announcementRepository.countPinned("SYSTEM")).thenReturn(3L);
            assertThrows(BusinessException.class, () -> new AnnouncementDomainService(announcementRepository).assertPinLimit("SYSTEM", 3));
            when(announcementRepository.countPinned("SYSTEM")).thenReturn(0L);
            new AnnouncementDomainService(announcementRepository).assertPinLimit("SYSTEM", 3);

            when(campaignRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new CampaignDomainService(campaignRepository).require(1L));
            when(campaignRepository.findByCode("C")).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new CampaignDomainService(campaignRepository).requireByCode("C"));

            when(recommendationSlotRepository.findBySlotCode("HOME")).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new RecommendationSlotDomainService(recommendationSlotRepository).requireByCode("HOME"));

            when(homeConfigurationRepository.findPublishedByChannel("APP")).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new HomeConfigurationDomainService(homeConfigurationRepository).requirePublished("APP"));

            when(sensitiveWordRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new SensitiveWordDomainService(sensitiveWordRepository).require(1L));

            when(appVersionRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> new AppVersionDomainService(appVersionRepository).require(1L));
        }

        @Test void specifications() {
            LocalDateTime now = LocalDateTime.now();
            TimeWindow tw = TimeWindow.of(now.minusDays(1), now.plusDays(1));
            assertTrue(BannerSpecification.isActive(Banner.builder().status(BannerStatus.ONLINE).timeWindow(tw).deleted(false).build(), now));
            assertFalse(BannerSpecification.isActive(null, now));
            assertTrue(AnnouncementSpecification.isVisible(Announcement.builder().status(AnnouncementStatus.PUBLISHED).deleted(false).build()));
            assertTrue(CampaignSpecification.isOnline(Campaign.builder().status(CampaignStatus.ONLINE).timeWindow(tw).deleted(false).build(), now));
            assertTrue(RecommendationSlotSpecification.isItemActive(RecommendItem.builder().status("ONLINE").timeWindow(tw).build(), now));
            assertTrue(RecommendationSlotSpecification.isEnabled(RecommendationSlot.builder().status(RecommendSlotStatus.ENABLED).deleted(false).build()));
            assertTrue(HomeConfigurationSpecification.isPublished(HomeConfiguration.builder().status(HomeConfigStatus.PUBLISHED).deleted(false).build()));
            assertTrue(StartupPageSpecification.isActive(StartupPage.builder().status("ONLINE").timeWindow(tw).deleted(false).build(), now));
            assertTrue(SensitiveWordSpecification.isEnabled(SensitiveWord.builder().status(SensitiveWordStatus.ENABLED).deleted(false).build()));
            assertTrue(AppVersionSpecification.isEffective(AppVersion.builder().status(AppVersionStatus.RELEASED).deleted(false).build()));
        }
    }
    """,
)

w(
    "application/assembler/OperationAssemblerCoverageTest.java",
    """
    package com.novaplay.module.operation.application.assembler;

    import com.novaplay.module.operation.api.dto.*;
    import com.novaplay.module.operation.domain.enums.*;
    import com.novaplay.module.operation.domain.model.*;
    import com.novaplay.module.operation.domain.model.vo.*;
    import org.junit.jupiter.api.Test;
    import java.time.LocalDateTime;
    import java.util.List;
    import static org.junit.jupiter.api.Assertions.*;

    class OperationAssemblerCoverageTest {
        @Test void assembleAll() {
            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);
            Banner b = Banner.builder().id(1L).slotCode("HOME").title("t").imageUrl("i")
                    .linkTarget(LinkTarget.of("NONE", null)).sortOrder(SortOrder.of(1))
                    .timeWindow(TimeWindow.of(start, end)).status(BannerStatus.ONLINE).build();
            assertEquals(1L, OperationAssembler.toBannerDTO(b).getBannerId());
            Announcement a = Announcement.builder().id(2L).title("t").content("c").category("SYSTEM")
                    .status(AnnouncementStatus.PUBLISHED).pinned(true).pinOrder(1).readCount(3).build();
            assertEquals(2L, OperationAssembler.toAnnouncementDTO(a).getAnnouncementId());
            Campaign c = Campaign.builder().id(3L).campaignCode("C").title("t").campaignType(CampaignType.CUSTOM)
                    .timeWindow(TimeWindow.of(start, end)).status(CampaignStatus.ONLINE).participantCount(1).build();
            assertEquals("C", OperationAssembler.toCampaignDTO(c).getCampaignCode());
            assertEquals("C", OperationAssembler.toCampaignSummaryDTO(c).getCampaignCode());
            RecommendationSlot slot = RecommendationSlot.builder().slotCode("HOME").slotName("n")
                    .status(RecommendSlotStatus.ENABLED).items(List.of(RecommendItem.builder().id(9L)
                            .targetRef(TargetRef.builder().targetType("GAME").targetId(1L).build())
                            .title("g").sortOrder(0).status("ONLINE").timeWindow(TimeWindow.of(start, end)).build())).build();
            assertEquals(1, OperationAssembler.toRecommendSlotDTO(slot).getItems().size());
            HomeConfiguration home = HomeConfiguration.builder().id(4L).channel("APP").configName("n")
                    .status(HomeConfigStatus.PUBLISHED).modules(List.of(HomeModule.builder()
                            .moduleCode("M").moduleType("BANNER").sortOrder(0).visible(true).build())).build();
            assertEquals(4L, OperationAssembler.toHomeConfigDTO(home).getConfigId());
            StartupPage page = StartupPage.builder().id(5L).platform("ANDROID").title("s").mediaUrl("m").mediaType("IMAGE")
                    .displaySeconds(3).skipSeconds(1).linkTarget(LinkTarget.of("NONE", null))
                    .timeWindow(TimeWindow.of(start, end)).status("ONLINE").sortOrder(0).build();
            assertEquals(5L, OperationAssembler.toStartupPageDTO(page).getStartupPageId());
            AppVersion v = AppVersion.builder().versionName("1.0").versionCode(10).forceUpdate(true)
                    .downloadUrl("u").releaseNotes("r").status(AppVersionStatus.RELEASED).build();
            assertTrue(OperationAssembler.toVersionCheckDTO(v, 1).isNeedUpdate());
            assertFalse(OperationAssembler.toVersionCheckDTO(null, 1).isNeedUpdate());
            assertFalse(OperationAssembler.match(List.of(), "hello").isMatched());
            SensitiveWord word = SensitiveWord.create("bad", "OTHER", "BLOCK");
            assertTrue(OperationAssembler.match(List.of(word), "this is bad").isMatched());
            assertFalse(OperationAssembler.match(null, null).isMatched());
        }
    }
    """,
)

w(
    "infrastructure/converter/OperationPersistenceConverterCoverageTest.java",
    """
    package com.novaplay.module.operation.infrastructure.converter;

    import com.novaplay.module.operation.domain.enums.*;
    import com.novaplay.module.operation.domain.model.*;
    import com.novaplay.module.operation.domain.model.vo.*;
    import com.novaplay.module.operation.infrastructure.persistence.dataobject.*;
    import org.junit.jupiter.api.Test;
    import java.time.LocalDateTime;
    import java.util.List;
    import static org.junit.jupiter.api.Assertions.*;

    class OperationPersistenceConverterCoverageTest {
        @Test void convertRoundTrip() {
            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);
            Banner banner = Banner.builder().id(1L).slotCode("HOME").title("t").imageUrl("i")
                    .linkTarget(LinkTarget.of("NONE", null)).sortOrder(SortOrder.of(1))
                    .timeWindow(TimeWindow.of(start, end)).status(BannerStatus.ONLINE).extJson("{}").deleted(false).build();
            BannerDO bdo = OperationPersistenceConverter.toBannerDO(banner);
            assertEquals(0, bdo.getDeleted());
            assertEquals("HOME", OperationPersistenceConverter.toBanner(bdo).getSlotCode());
            assertNull(OperationPersistenceConverter.toBanner(null));

            Announcement ann = Announcement.builder().id(2L).title("t").content("c").category("SYSTEM")
                    .status(AnnouncementStatus.PUBLISHED).pinned(true).pinOrder(1).readCount(2)
                    .publishedAt(start).coverUrl("c").extJson("{}").deleted(false).build();
            assertTrue(OperationPersistenceConverter.toAnnouncement(OperationPersistenceConverter.toAnnouncementDO(ann)).isPinned());

            Campaign camp = Campaign.builder().id(3L).campaignCode("C").title("t").description("d")
                    .campaignType(CampaignType.CUSTOM).coverUrl("c").timeWindow(TimeWindow.of(start, end))
                    .status(CampaignStatus.ONLINE).participantCount(1).ruleSummary("r").extJson("{}").deleted(false).build();
            CampaignRuleDO rule = new CampaignRuleDO();
            rule.setId(1L); rule.setCampaignId(3L); rule.setRuleCode("R"); rule.setRuleType("JOIN");
            rule.setRuleExprJson("{}"); rule.setSortOrder(0); rule.setStatus("ENABLED");
            PrizeDO prize = new PrizeDO();
            prize.setId(1L); prize.setCampaignId(3L); prize.setPrizeCode("P"); prize.setPrizeName("n");
            prize.setPrizeType("POINT"); prize.setSortOrder(0); prize.setStatus("ENABLED");
            Campaign loaded = OperationPersistenceConverter.toCampaign(OperationPersistenceConverter.toCampaignDO(camp), List.of(rule), List.of(prize));
            assertEquals(1, loaded.getRules().size());

            RecommendSlotDO slot = new RecommendSlotDO();
            slot.setId(1L); slot.setSlotCode("HOME"); slot.setSlotName("n"); slot.setStatus("ENABLED"); slot.setDeleted(0);
            RecommendItemDO item = new RecommendItemDO();
            item.setId(1L); item.setSlotId(1L); item.setTargetType("GAME"); item.setTargetId(1L);
            item.setTitle("t"); item.setSortOrder(0); item.setStatus("ONLINE"); item.setStartAt(start); item.setEndAt(end);
            assertEquals("HOME", OperationPersistenceConverter.toRecommendSlot(slot, List.of(item)).getSlotCode());

            HomeConfigurationDO home = new HomeConfigurationDO();
            home.setId(1L); home.setChannel("APP"); home.setConfigName("n"); home.setStatus("PUBLISHED"); home.setDeleted(0);
            HomeModuleDO mod = new HomeModuleDO();
            mod.setId(1L); mod.setConfigId(1L); mod.setModuleCode("M"); mod.setModuleType("BANNER");
            mod.setSortOrder(0); mod.setVisible(true);
            assertEquals("APP", OperationPersistenceConverter.toHomeConfig(home, List.of(mod)).getChannel());

            StartupPageDO sp = new StartupPageDO();
            sp.setId(1L); sp.setPlatform("ANDROID"); sp.setTitle("t"); sp.setMediaUrl("m"); sp.setMediaType("IMAGE");
            sp.setDisplaySeconds(3); sp.setSkipSeconds(1); sp.setLinkType("NONE"); sp.setStartAt(start); sp.setEndAt(end);
            sp.setStatus("ONLINE"); sp.setSortOrder(0); sp.setDeleted(0);
            assertEquals("ANDROID", OperationPersistenceConverter.toStartupPage(sp).getPlatform());

            SensitiveWordDO sw = new SensitiveWordDO();
            sw.setId(1L); sw.setWord("bad"); sw.setWordNormalized("bad"); sw.setCategory("OTHER");
            sw.setLevel("WARN"); sw.setStatus("ENABLED"); sw.setSource("MANUAL"); sw.setDeleted(0);
            assertTrue(OperationPersistenceConverter.toSensitiveWord(sw).isEnabled());

            AppVersionDO av = new AppVersionDO();
            av.setId(1L); av.setPlatform("ANDROID"); av.setVersionName("1"); av.setVersionCode(1);
            av.setReleaseChannel("FULL"); av.setStatus("RELEASED"); av.setForceUpdate(true);
            av.setDownloadUrl("u"); av.setGrayRatio(0); av.setDeleted(0);
            assertTrue(OperationPersistenceConverter.toAppVersion(av).isForceUpdate());

            OperationOutboxEventDO od = new OperationOutboxEventDO();
            od.setId(1L); od.setEventId("e"); od.setEventType("T"); od.setRoutingKey("k");
            od.setPayloadJson("{}"); od.setStatus("PENDING"); od.setRetryCount(0);
            OperationOutboxEvent oe = OperationPersistenceConverter.toOutbox(od);
            assertEquals("e", OperationPersistenceConverter.toOutboxDO(oe).getEventId());
        }
    }
    """,
)

w(
    "application/support/OperationCacheKeysTest.java",
    """
    package com.novaplay.module.operation.application.support;

    import org.junit.jupiter.api.Test;
    import static org.junit.jupiter.api.Assertions.*;

    class OperationCacheKeysTest {
        @Test void keys() {
            assertEquals("ops:banner:HOME", OperationCacheKeys.banner("HOME"));
            assertEquals("ops:announcement:ALL", OperationCacheKeys.announcement("ALL"));
            assertEquals("ops:campaign:C1", OperationCacheKeys.campaign("C1"));
            assertEquals("ops:campaign:list:ONLINE", OperationCacheKeys.campaignList("ONLINE"));
            assertEquals("ops:recommend:HOT", OperationCacheKeys.recommend("HOT"));
            assertEquals("ops:home:APP", OperationCacheKeys.home("APP"));
            assertEquals("ops:startup:ANDROID", OperationCacheKeys.startup("ANDROID"));
            assertEquals("ops:version:IOS", OperationCacheKeys.version("IOS"));
            assertEquals("ops:sensitive:dict", OperationCacheKeys.sensitiveDict());
            assertEquals("ops:mq:idempotent:e1", OperationCacheKeys.mqIdempotent("e1"));
            assertNotNull(OperationCacheKeys.BANNER_TTL);
            assertNotNull(OperationCacheKeys.MQ_IDEMPOTENT_TTL);
        }
    }
    """,
)

w(
    "domain/event/DomainEventsCoverageTest.java",
    """
    package com.novaplay.module.operation.domain.event;

    import org.junit.jupiter.api.Test;
    import static org.junit.jupiter.api.Assertions.*;

    class DomainEventsCoverageTest {
        @Test void constructAll() {
            assertEquals("1", new BannerCreatedEvent(1L, "HOME").getAggregateId());
            assertEquals("Banner", new BannerUpdatedEvent(1L, "HOME").getAggregateType());
            assertNotNull(new BannerEnabledEvent(1L, "HOME").getEventId());
            assertNotNull(new BannerDisabledEvent(1L, "HOME").getEventId());
            assertNotNull(new BannerDeletedEvent(1L, "HOME").getEventId());
            assertNotNull(new AnnouncementPublishedEvent(1L, "SYSTEM").getEventId());
            assertNotNull(new AnnouncementUpdatedEvent(1L).getEventId());
            assertNotNull(new AnnouncementWithdrawnEvent(1L).getEventId());
            assertNotNull(new AnnouncementDeletedEvent(1L).getEventId());
            assertNotNull(new AnnouncementReadEvent(1L, 2L).getEventId());
            assertNotNull(new CampaignCreatedEvent(1L, "C").getEventId());
            assertNotNull(new CampaignPublishedEvent(1L, "C").getEventId());
            assertNotNull(new CampaignStartedEvent(1L, "C").getEventId());
            assertNotNull(new CampaignFinishedEvent(1L, "C").getEventId());
            assertNotNull(new CampaignCancelledEvent(1L, "C").getEventId());
            assertNotNull(new CampaignPrizeIssuedEvent(1L, "P1", 3L).getEventId());
            assertNotNull(new RecommendationSlotChangedEvent("HOME").getEventId());
            assertNotNull(new HomeConfigurationPublishedEvent("APP", 1L).getEventId());
            assertNotNull(new AppVersionChangedEvent("ANDROID", 1L).getEventId());
            assertNotNull(new StartupPageChangedEvent("ANDROID", 1L).getEventId());
            assertNotNull(new SensitiveWordDictionaryChangedEvent(1).getEventId());
        }
    }
    """,
)

print("done")
