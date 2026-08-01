package com.novaplay.module.companion.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.companion.application.command.*;
import com.novaplay.module.companion.application.dto.CompanionDetailDTO;
import com.novaplay.module.companion.application.dto.CompanionHomepageDTO;
import com.novaplay.module.companion.application.query.CompanionDetailQuery;
import com.novaplay.module.companion.application.service.*;
import com.novaplay.module.companion.interfaces.web.request.ApplyCompanionRequest;
import com.novaplay.module.companion.interfaces.web.request.UpdateProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companions")
@RequiredArgsConstructor
public class CompanionController {

    private final CompanionApplicationService applicationService;
    private final CompanionQueryApplicationService queryApplicationService;
    private final CompanionGameApplicationService gameApplicationService;
    private final CompanionServiceApplicationService serviceApplicationService;
    private final CompanionScheduleApplicationService scheduleApplicationService;
    private final CompanionStatusApplicationService statusApplicationService;
    private final CompanionTagApplicationService tagApplicationService;

    @PostMapping("/apply")
    public Result<Long> apply(@RequestBody ApplyCompanionRequest request) {
        ApplyCompanionCommand cmd = new ApplyCompanionCommand();
        cmd.setUserId(request.getUserId());
        cmd.setApplyReason(request.getApplyReason());
        return Result.success(applicationService.apply(cmd));
    }

    @PostMapping("/reapply")
    public Result<Long> reapply(@RequestBody ApplyCompanionRequest request) {
        ApplyCompanionCommand cmd = new ApplyCompanionCommand();
        cmd.setUserId(request.getUserId());
        cmd.setApplyReason(request.getApplyReason());
        return Result.success(applicationService.reapply(cmd));
    }

    @DeleteMapping("/apply")
    public Result<Void> cancelApply(@RequestParam Long userId) {
        applicationService.cancelApply(userId);
        return Result.success();
    }

    @PutMapping("/{id}/profile")
    public Result<Void> updateProfile(@PathVariable("id") Long companionId,
                                      @RequestBody UpdateProfileRequest request) {
        UpdateProfileCommand cmd = new UpdateProfileCommand();
        cmd.setCompanionId(companionId);
        cmd.setIntro(request.getIntro());
        cmd.setAvatarUrl(request.getAvatarUrl());
        cmd.setCoverUrl(request.getCoverUrl());
        cmd.setVoiceUrl(request.getVoiceUrl());
        cmd.setVoiceOssId(request.getVoiceOssId());
        applicationService.updateProfile(cmd);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<CompanionDetailDTO> detail(@PathVariable("id") Long companionId) {
        CompanionDetailQuery query = new CompanionDetailQuery();
        query.setCompanionId(companionId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/{id}/homepage")
    public Result<CompanionHomepageDTO> homepage(@PathVariable("id") Long companionId) {
        return Result.success(queryApplicationService.getHomepage(companionId));
    }

    @PostMapping("/{id}/quit")
    public Result<Void> quit(@PathVariable("id") Long companionId) {
        applicationService.quit(companionId);
        return Result.success();
    }

    @PutMapping("/{id}/games")
    public Result<Long> bindGame(@PathVariable("id") Long companionId,
                                 @RequestBody BindGameCommand request) {
        request.setCompanionId(companionId);
        return Result.success(gameApplicationService.bindGame(request));
    }

    @DeleteMapping("/{id}/games/{gameId}")
    public Result<Void> unbindGame(@PathVariable("id") Long companionId,
                                   @PathVariable Long gameId) {
        gameApplicationService.unbindGame(companionId, gameId);
        return Result.success();
    }

    @PutMapping("/{id}/services")
    public Result<Void> updateServices(@PathVariable("id") Long companionId,
                                       @RequestBody UpdateServicesCommand request) {
        request.setCompanionId(companionId);
        serviceApplicationService.updateServices(request);
        return Result.success();
    }

    @PutMapping("/{id}/prices")
    public Result<Void> updatePrices(@PathVariable("id") Long companionId,
                                     @RequestBody UpdatePricesCommand request) {
        request.setCompanionId(companionId);
        serviceApplicationService.updatePrices(request);
        return Result.success();
    }

    @PutMapping("/{id}/skills")
    public Result<Void> submitSkill(@PathVariable("id") Long companionId,
                                    @RequestBody SubmitSkillCommand request) {
        request.setCompanionId(companionId);
        gameApplicationService.submitSkill(request);
        return Result.success();
    }

    @PutMapping("/{id}/tags")
    public Result<Void> updateTags(@PathVariable("id") Long companionId,
                                   @RequestBody UpdateTagsCommand request) {
        request.setCompanionId(companionId);
        tagApplicationService.updateTags(request);
        return Result.success();
    }

    @PutMapping("/{id}/schedule")
    public Result<Long> updateSchedule(@PathVariable("id") Long companionId,
                                       @RequestBody UpdateScheduleCommand request) {
        request.setCompanionId(companionId);
        return Result.success(scheduleApplicationService.updateSchedule(request));
    }

    @PutMapping("/{id}/online")
    public Result<Void> updateOnline(@PathVariable("id") Long companionId,
                                     @RequestBody UpdateOnlineCommand request) {
        request.setCompanionId(companionId);
        statusApplicationService.updateOnline(request);
        return Result.success();
    }

    @PutMapping("/{id}/accept")
    public Result<Void> updateAccept(@PathVariable("id") Long companionId,
                                     @RequestBody UpdateAcceptCommand request) {
        request.setCompanionId(companionId);
        statusApplicationService.updateAccept(request);
        return Result.success();
    }
}
