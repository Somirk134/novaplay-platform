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
            assertTrue(OperationAssembler.toVersionCheckDTO(v, 1).getNeedUpdate());
            assertFalse(OperationAssembler.toVersionCheckDTO(null, 1).getNeedUpdate());
            assertFalse(OperationAssembler.match(List.of(), "hello").getMatched());
            SensitiveWord word = SensitiveWord.create("bad", "OTHER", "BLOCK");
            assertTrue(OperationAssembler.match(List.of(word), "this is bad").getMatched());
            assertFalse(OperationAssembler.match(null, null).getMatched());
    }
}
