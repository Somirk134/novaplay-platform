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
