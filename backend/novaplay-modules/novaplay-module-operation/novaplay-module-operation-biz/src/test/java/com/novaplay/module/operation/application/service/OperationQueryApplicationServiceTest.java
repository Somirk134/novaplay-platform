package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.api.dto.ListActiveBannersQuery;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.domain.repository.*;
import com.novaplay.module.operation.domain.service.HomeConfigurationDomainService;
import org.junit.jupiter.api.DisplayName;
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
class OperationQueryApplicationServiceTest {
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

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new OperationQueryApplicationService(bannerRepository, announcementRepository,
                campaignRepository, recommendationSlotRepository, homeConfigurationRepository,
                startupPageRepository, appVersionRepository, sensitiveWordRepository,
                cacheGateway, homeConfigurationDomainService);
    }

    @Test
    @DisplayName("listActiveBanners loads from repository on cache miss")
    void listBanners() {
        when(cacheGateway.getBanners("HOME")).thenReturn(Optional.empty());
        Banner banner = BannerFactory.create("HOME", "t", "img", "NONE", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), 0);
        when(bannerRepository.findActiveBySlot("HOME")).thenReturn(List.of(banner));
        ListActiveBannersQuery q = new ListActiveBannersQuery();
        q.setSlot("HOME");
        assertThat(service.listActiveBanners(q)).hasSize(1);
        org.mockito.Mockito.verify(cacheGateway).putBanners(org.mockito.ArgumentMatchers.eq("HOME"), org.mockito.ArgumentMatchers.any());
    }
}
