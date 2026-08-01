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
