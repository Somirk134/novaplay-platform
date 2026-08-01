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
            a.publish(LocalDateTime.now());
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
