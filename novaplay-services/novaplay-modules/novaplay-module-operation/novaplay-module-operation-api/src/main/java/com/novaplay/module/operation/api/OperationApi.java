package com.novaplay.module.operation.api;

import com.novaplay.module.operation.api.dto.*;

public interface OperationApi {

    Long createBanner(CreateBannerCommand command);

    void updateBanner(UpdateBannerCommand command);

    void publishBanner(PublishBannerCommand command);

    void unpublishBanner(UnpublishBannerCommand command);

    void reorderBanners(ReorderBannerCommand command);

    Long publishAnnouncement(PublishAnnouncementCommand command);

    void withdrawAnnouncement(WithdrawAnnouncementCommand command);

    void pinAnnouncement(PinAnnouncementCommand command);

    void recordAnnouncementRead(RecordAnnouncementReadCommand command);

    Long createCampaign(CreateCampaignCommand command);

    void onlineCampaign(OnlineCampaignCommand command);

    void offlineCampaign(OfflineCampaignCommand command);

    void upsertRecommendItems(UpsertRecommendItemsCommand command);

    Long publishHomeConfiguration(PublishHomeConfigurationCommand command);

    ImportResultDTO importSensitiveWords(ImportSensitiveWordsCommand command);

    Long createAppVersion(CreateAppVersionCommand command);

    void grayReleaseVersion(GrayReleaseVersionCommand command);

    void fullReleaseVersion(FullReleaseVersionCommand command);
}
