package com.novaplay.module.operation.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.operation.api.OperationApi;
import com.novaplay.module.operation.api.OperationQueryApi;
import com.novaplay.module.operation.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
public class OperationController {
    private final OperationApi operationApi;
    private final OperationQueryApi operationQueryApi;

    @GetMapping("/api/v1/banner")
    public Result<List<BannerDTO>> banners(ListActiveBannersQuery query) {
        return Result.success(operationQueryApi.listActiveBanners(query));
    }

    @GetMapping("/api/v1/announcement")
    public Result<PageResult<AnnouncementDTO>> announcements(ListAnnouncementsQuery query) {
        return Result.success(operationQueryApi.listAnnouncements(query));
    }

    @GetMapping("/api/v1/announcement/{id}")
    public Result<AnnouncementDTO> announcement(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        GetAnnouncementQuery q = new GetAnnouncementQuery();
        q.setAnnouncementId(id);
        q.setUserId(userId);
        return Result.success(operationQueryApi.getAnnouncement(q));
    }

    @PostMapping("/api/v1/announcement/{id}/read")
    public Result<Void> readAnnouncement(@PathVariable Long id, @RequestParam Long userId) {
        RecordAnnouncementReadCommand cmd = new RecordAnnouncementReadCommand();
        cmd.setAnnouncementId(id);
        cmd.setUserId(userId);
        operationApi.recordAnnouncementRead(cmd);
        return Result.success();
    }

    @GetMapping("/api/v1/campaign")
    public Result<PageResult<CampaignSummaryDTO>> campaigns(ListOnlineCampaignsQuery query) {
        return Result.success(operationQueryApi.listOnlineCampaigns(query));
    }

    @GetMapping("/api/v1/campaign/{code}")
    public Result<CampaignDTO> campaign(@PathVariable String code) {
        GetCampaignQuery q = new GetCampaignQuery();
        q.setCampaignCode(code);
        return Result.success(operationQueryApi.getCampaign(q));
    }

    @GetMapping("/api/v1/recommendation/{slotCode}")
    public Result<RecommendationSlotDTO> recommendation(@PathVariable String slotCode) {
        GetRecommendSlotQuery q = new GetRecommendSlotQuery();
        q.setSlotCode(slotCode);
        return Result.success(operationQueryApi.getRecommendSlot(q));
    }

    @GetMapping("/api/v1/home")
    public Result<HomeConfigurationDTO> home(GetHomeConfigurationQuery query) {
        return Result.success(operationQueryApi.getHomeConfiguration(query));
    }

    @GetMapping("/api/v1/startup")
    public Result<StartupPageDTO> startup(GetStartupPageQuery query) {
        return Result.success(operationQueryApi.getStartupPage(query));
    }

    @GetMapping("/api/v1/version/check")
    public Result<AppVersionCheckDTO> versionCheck(CheckAppVersionQuery query) {
        return Result.success(operationQueryApi.checkAppVersion(query));
    }
}
