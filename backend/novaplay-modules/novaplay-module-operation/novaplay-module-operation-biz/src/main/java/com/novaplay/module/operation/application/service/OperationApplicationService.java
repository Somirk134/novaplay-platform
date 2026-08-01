package com.novaplay.module.operation.application.service;

import com.novaplay.module.operation.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationApplicationService {
    private final BannerApplicationService bannerApplicationService;
    private final AnnouncementApplicationService announcementApplicationService;
    private final CampaignApplicationService campaignApplicationService;
    private final RecommendationApplicationService recommendationApplicationService;
    private final HomeConfigurationApplicationService homeConfigurationApplicationService;
    private final SensitiveWordApplicationService sensitiveWordApplicationService;
    private final AppVersionApplicationService appVersionApplicationService;

    public Long createBanner(CreateBannerCommand command) { return bannerApplicationService.create(command); }
    public void updateBanner(UpdateBannerCommand command) { bannerApplicationService.update(command); }
    public void publishBanner(PublishBannerCommand command) { bannerApplicationService.publish(command); }
    public void unpublishBanner(UnpublishBannerCommand command) { bannerApplicationService.unpublish(command); }
    public void reorderBanners(ReorderBannerCommand command) { bannerApplicationService.reorder(command); }
    public Long publishAnnouncement(PublishAnnouncementCommand command) { return announcementApplicationService.publish(command); }
    public void withdrawAnnouncement(WithdrawAnnouncementCommand command) { announcementApplicationService.withdraw(command); }
    public void pinAnnouncement(PinAnnouncementCommand command) { announcementApplicationService.pin(command); }
    public void recordAnnouncementRead(RecordAnnouncementReadCommand command) { announcementApplicationService.recordRead(command); }
    public Long createCampaign(CreateCampaignCommand command) { return campaignApplicationService.create(command); }
    public void onlineCampaign(OnlineCampaignCommand command) { campaignApplicationService.online(command); }
    public void offlineCampaign(OfflineCampaignCommand command) { campaignApplicationService.offline(command); }
    public void upsertRecommendItems(UpsertRecommendItemsCommand command) { recommendationApplicationService.upsertItems(command); }
    public Long publishHomeConfiguration(PublishHomeConfigurationCommand command) { return homeConfigurationApplicationService.publish(command); }
    public ImportResultDTO importSensitiveWords(ImportSensitiveWordsCommand command) { return sensitiveWordApplicationService.importWords(command); }
    public Long createAppVersion(CreateAppVersionCommand command) { return appVersionApplicationService.create(command); }
    public void grayReleaseVersion(GrayReleaseVersionCommand command) { appVersionApplicationService.grayRelease(command); }
    public void fullReleaseVersion(FullReleaseVersionCommand command) { appVersionApplicationService.fullRelease(command); }
}
