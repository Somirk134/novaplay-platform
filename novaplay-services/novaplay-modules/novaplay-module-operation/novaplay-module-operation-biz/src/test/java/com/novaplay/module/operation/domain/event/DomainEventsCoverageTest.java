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
