package com.novaplay.module.operation.infrastructure.api;

import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.application.service.OperationApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationApiImpl implements OperationApi {
    private final OperationApplicationService applicationService;

    @Override public Long createBanner(CreateBannerCommand command) { return applicationService.createBanner(command); }
    @Override public void updateBanner(UpdateBannerCommand command) { applicationService.updateBanner(command); }
    @Override public void publishBanner(PublishBannerCommand command) { applicationService.publishBanner(command); }
    @Override public void unpublishBanner(UnpublishBannerCommand command) { applicationService.unpublishBanner(command); }
    @Override public void reorderBanners(ReorderBannerCommand command) { applicationService.reorderBanners(command); }
    @Override public Long publishAnnouncement(PublishAnnouncementCommand command) { return applicationService.publishAnnouncement(command); }
    @Override public void withdrawAnnouncement(WithdrawAnnouncementCommand command) { applicationService.withdrawAnnouncement(command); }
    @Override public void pinAnnouncement(PinAnnouncementCommand command) { applicationService.pinAnnouncement(command); }
    @Override public void recordAnnouncementRead(RecordAnnouncementReadCommand command) { applicationService.recordAnnouncementRead(command); }
    @Override public Long createCampaign(CreateCampaignCommand command) { return applicationService.createCampaign(command); }
    @Override public void onlineCampaign(OnlineCampaignCommand command) { applicationService.onlineCampaign(command); }
    @Override public void offlineCampaign(OfflineCampaignCommand command) { applicationService.offlineCampaign(command); }
    @Override public void upsertRecommendItems(UpsertRecommendItemsCommand command) { applicationService.upsertRecommendItems(command); }
    @Override public Long publishHomeConfiguration(PublishHomeConfigurationCommand command) { return applicationService.publishHomeConfiguration(command); }
    @Override public ImportResultDTO importSensitiveWords(ImportSensitiveWordsCommand command) { return applicationService.importSensitiveWords(command); }
    @Override public Long createAppVersion(CreateAppVersionCommand command) { return applicationService.createAppVersion(command); }
    @Override public void grayReleaseVersion(GrayReleaseVersionCommand command) { applicationService.grayReleaseVersion(command); }
    @Override public void fullReleaseVersion(FullReleaseVersionCommand command) { applicationService.fullReleaseVersion(command); }
}
