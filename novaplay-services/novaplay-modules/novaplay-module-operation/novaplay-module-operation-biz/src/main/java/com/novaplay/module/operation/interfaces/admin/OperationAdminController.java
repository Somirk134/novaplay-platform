package com.novaplay.module.operation.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationAdminController {
    private final OperationApi operationApi;
    private final OperationQueryApi operationQueryApi;

    @PostMapping("/banner")
    public Result<Long> createBanner(@RequestBody CreateBannerCommand command) {
        return Result.success(operationApi.createBanner(command));
    }

    @PutMapping("/banner/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody UpdateBannerCommand command) {
        command.setBannerId(id);
        operationApi.updateBanner(command);
        return Result.success();
    }

    @PostMapping("/banner/{id}/publish")
    public Result<Void> publishBanner(@PathVariable Long id) {
        PublishBannerCommand cmd = new PublishBannerCommand();
        cmd.setBannerId(id);
        operationApi.publishBanner(cmd);
        return Result.success();
    }

    @PostMapping("/banner/{id}/unpublish")
    public Result<Void> unpublishBanner(@PathVariable Long id) {
        UnpublishBannerCommand cmd = new UnpublishBannerCommand();
        cmd.setBannerId(id);
        operationApi.unpublishBanner(cmd);
        return Result.success();
    }

    @PutMapping("/banner/reorder")
    public Result<Void> reorderBanners(@RequestBody ReorderBannerCommand command) {
        operationApi.reorderBanners(command);
        return Result.success();
    }

    @PostMapping("/announcement")
    public Result<Long> publishAnnouncement(@RequestBody PublishAnnouncementCommand command) {
        return Result.success(operationApi.publishAnnouncement(command));
    }

    @PostMapping("/announcement/{id}/withdraw")
    public Result<Void> withdrawAnnouncement(@PathVariable Long id) {
        WithdrawAnnouncementCommand cmd = new WithdrawAnnouncementCommand();
        cmd.setAnnouncementId(id);
        operationApi.withdrawAnnouncement(cmd);
        return Result.success();
    }

    @PostMapping("/announcement/{id}/pin")
    public Result<Void> pinAnnouncement(@PathVariable Long id, @RequestParam boolean pinned) {
        PinAnnouncementCommand cmd = new PinAnnouncementCommand();
        cmd.setAnnouncementId(id);
        cmd.setPinned(pinned);
        operationApi.pinAnnouncement(cmd);
        return Result.success();
    }

    @PostMapping("/campaign")
    public Result<Long> createCampaign(@RequestBody CreateCampaignCommand command) {
        return Result.success(operationApi.createCampaign(command));
    }

    @PostMapping("/campaign/{id}/online")
    public Result<Void> onlineCampaign(@PathVariable Long id) {
        OnlineCampaignCommand cmd = new OnlineCampaignCommand();
        cmd.setCampaignId(id);
        operationApi.onlineCampaign(cmd);
        return Result.success();
    }

    @PostMapping("/campaign/{id}/offline")
    public Result<Void> offlineCampaign(@PathVariable Long id) {
        OfflineCampaignCommand cmd = new OfflineCampaignCommand();
        cmd.setCampaignId(id);
        operationApi.offlineCampaign(cmd);
        return Result.success();
    }

    @GetMapping("/recommendation/{slotCode}")
    public Result<RecommendationSlotDTO> getRecommend(@PathVariable String slotCode) {
        GetRecommendSlotQuery q = new GetRecommendSlotQuery();
        q.setSlotCode(slotCode);
        return Result.success(operationQueryApi.getRecommendSlot(q));
    }

    @PutMapping("/recommendation/{slotCode}")
    public Result<Void> upsertRecommend(@PathVariable String slotCode, @RequestBody UpsertRecommendItemsCommand command) {
        command.setSlotCode(slotCode);
        operationApi.upsertRecommendItems(command);
        return Result.success();
    }

    @GetMapping("/home")
    public Result<HomeConfigurationDTO> getHome(GetHomeConfigurationQuery query) {
        return Result.success(operationQueryApi.getHomeConfiguration(query));
    }

    @PutMapping("/home")
    public Result<Long> publishHome(@RequestBody PublishHomeConfigurationCommand command) {
        return Result.success(operationApi.publishHomeConfiguration(command));
    }

    @PostMapping("/version")
    public Result<Long> createVersion(@RequestBody CreateAppVersionCommand command) {
        return Result.success(operationApi.createAppVersion(command));
    }

    @PostMapping("/version/{id}/gray")
    public Result<Void> grayVersion(@PathVariable Long id, @RequestBody GrayReleaseVersionCommand command) {
        command.setVersionId(id);
        operationApi.grayReleaseVersion(command);
        return Result.success();
    }

    @PostMapping("/version/{id}/release")
    public Result<Void> releaseVersion(@PathVariable Long id) {
        FullReleaseVersionCommand cmd = new FullReleaseVersionCommand();
        cmd.setVersionId(id);
        operationApi.fullReleaseVersion(cmd);
        return Result.success();
    }

    @PostMapping("/sensitive-word/import")
    public Result<ImportResultDTO> importSensitiveWords(@RequestBody ImportSensitiveWordsCommand command) {
        return Result.success(operationApi.importSensitiveWords(command));
    }

    @PostMapping("/sensitive-word/match")
    public Result<SensitiveMatchDTO> matchSensitiveWords(@RequestBody MatchSensitiveWordsQuery query) {
        return Result.success(operationQueryApi.matchSensitiveWords(query));
    }
}
