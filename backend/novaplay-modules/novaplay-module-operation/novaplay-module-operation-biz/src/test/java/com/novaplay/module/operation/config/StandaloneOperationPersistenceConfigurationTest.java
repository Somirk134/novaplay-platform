package com.novaplay.module.operation.config;

import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.repository.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class StandaloneOperationPersistenceConfigurationTest {
    private final StandaloneOperationPersistenceConfiguration config = new StandaloneOperationPersistenceConfiguration();

    @Test void noopRepositories_returnSafeDefaults() {
        BannerRepository bannerRepo = config.bannerRepository();
        assertThat(bannerRepo.findById(1L)).isEmpty();
        assertThat(bannerRepo.findBySlot("HOME")).isEmpty();
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        assertThat(bannerRepo.save(banner).getSlotCode()).isEqualTo("HOME");
        bannerRepo.update(banner);
        bannerRepo.deleteById(1L);

        AnnouncementRepository annRepo = config.announcementRepository();
        assertThat(annRepo.findPublished("SYSTEM", 0, 10)).isEmpty();
        assertThat(annRepo.countPublished("SYSTEM")).isZero();
        assertThat(annRepo.existsRead(1L, 9L)).isFalse();
        annRepo.saveRead(1L, 9L);

        CampaignRepository campRepo = config.campaignRepository();
        assertThat(campRepo.existsByCode("C1")).isFalse();
        assertThat(campRepo.findOnline(0, 10)).isEmpty();

        RecommendationSlotRepository recRepo = config.recommendationSlotRepository();
        assertThat(recRepo.findBySlotCode("HOME")).isEmpty();

        HomeConfigurationRepository homeRepo = config.homeConfigurationRepository();
        assertThat(homeRepo.findPublishedByChannel("APP")).isEmpty();
        homeRepo.unpublishChannel("APP");

        StartupPageRepository startupRepo = config.startupPageRepository();
        assertThat(startupRepo.findActiveByPlatform("ANDROID")).isEmpty();
        assertThat(startupRepo.findAll()).isEmpty();

        SensitiveWordRepository swRepo = config.sensitiveWordRepository();
        assertThat(swRepo.findEnabled()).isEmpty();
        swRepo.saveBatch(List.of());

        AppVersionRepository verRepo = config.appVersionRepository();
        assertThat(verRepo.findLatestEffective("ANDROID")).isEmpty();

        OutboxRepository outboxRepo = config.operationOutboxRepository();
        OperationOutboxEvent event = OperationOutboxEvent.builder().eventId("e1").eventType("T")
                .routingKey("rk").payloadJson("{}").build();
        assertThat(outboxRepo.save(event).getEventId()).isEqualTo("e1");
        assertThat(outboxRepo.findPending(LocalDateTime.now(), 10)).isEmpty();
    }
}
