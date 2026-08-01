package com.novaplay.module.studio.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.studio.api.dto.StudioBriefDTO;
import com.novaplay.module.studio.api.dto.StudioStatisticsDTO;
import com.novaplay.module.studio.application.command.*;
import com.novaplay.module.studio.application.dto.StudioDetailDTO;
import com.novaplay.module.studio.application.dto.StudioMemberDetailDTO;
import com.novaplay.module.studio.application.query.StudioDetailQuery;
import com.novaplay.module.studio.application.service.*;
import com.novaplay.module.studio.interfaces.web.request.ApplyStudioRequest;
import com.novaplay.module.studio.interfaces.web.request.UpdateNoticeRequest;
import com.novaplay.module.studio.interfaces.web.request.UpdateProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/studios")
@RequiredArgsConstructor
public class StudioController {

    private final StudioApplicationService applicationService;
    private final StudioQueryApplicationService queryApplicationService;
    private final StudioMemberApplicationService memberApplicationService;
    private final StudioStatisticsApplicationService statisticsApplicationService;

    @PostMapping("/apply")
    public Result<Long> apply(@RequestBody ApplyStudioRequest request) {
        ApplyStudioCommand cmd = new ApplyStudioCommand();
        cmd.setUserId(request.getUserId());
        cmd.setStudioName(request.getStudioName());
        cmd.setApplyReason(request.getApplyReason());
        return Result.success(applicationService.apply(cmd));
    }

    @PostMapping("/reapply")
    public Result<Long> reapply(@RequestBody ApplyStudioRequest request) {
        ApplyStudioCommand cmd = new ApplyStudioCommand();
        cmd.setUserId(request.getUserId());
        cmd.setStudioName(request.getStudioName());
        cmd.setApplyReason(request.getApplyReason());
        return Result.success(applicationService.reapply(cmd));
    }

    @DeleteMapping("/apply")
    public Result<Void> cancelApply(@RequestParam Long userId) {
        applicationService.cancelApply(userId);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<StudioDetailDTO> detail(@PathVariable("id") Long studioId) {
        StudioDetailQuery query = new StudioDetailQuery();
        query.setStudioId(studioId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/{id}/notice")
    public Result<String> notice(@PathVariable("id") Long studioId) {
        return Result.success(queryApplicationService.getNotice(studioId));
    }

    @PutMapping("/{id}/profile")
    public Result<Void> updateProfile(@PathVariable("id") Long studioId,
                                      @RequestBody UpdateProfileRequest request) {
        UpdateProfileCommand cmd = new UpdateProfileCommand();
        cmd.setStudioId(studioId);
        cmd.setStudioName(request.getStudioName());
        cmd.setIntro(request.getIntro());
        cmd.setLogoUrl(request.getLogoUrl());
        cmd.setCoverUrl(request.getCoverUrl());
        applicationService.updateProfile(cmd);
        return Result.success();
    }

    @PutMapping("/{id}/notice")
    public Result<Void> updateNotice(@PathVariable("id") Long studioId,
                                     @RequestBody UpdateNoticeRequest request) {
        UpdateNoticeCommand cmd = new UpdateNoticeCommand();
        cmd.setStudioId(studioId);
        cmd.setNotice(request.getNotice());
        applicationService.updateNotice(cmd);
        return Result.success();
    }

    @GetMapping("/hot")
    public Result<List<StudioBriefDTO>> hot(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(queryApplicationService.listHotStudios(limit));
    }

    @GetMapping("/recommended")
    public Result<List<StudioBriefDTO>> recommended(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(queryApplicationService.listRecommendedStudios(limit));
    }

    @GetMapping("/{id}/members")
    public Result<List<StudioMemberDetailDTO>> members(@PathVariable("id") Long studioId) {
        return Result.success(queryApplicationService.listMembers(studioId));
    }

    @GetMapping("/{id}/statistics")
    public Result<StudioStatisticsDTO> statistics(@PathVariable("id") Long studioId) {
        return Result.success(statisticsApplicationService.getStatistics(studioId));
    }

    @PostMapping("/{id}/members/join")
    public Result<Void> join(@PathVariable("id") Long studioId, @RequestBody JoinMemberCommand request) {
        request.setStudioId(studioId);
        memberApplicationService.join(request);
        return Result.success();
    }

    @PostMapping("/{id}/members/{companionId}/quit")
    public Result<Void> quit(@PathVariable("id") Long studioId, @PathVariable Long companionId) {
        memberApplicationService.quit(studioId, companionId);
        return Result.success();
    }

    @PostMapping("/{id}/members/invite")
    public Result<Void> invite(@PathVariable("id") Long studioId, @RequestBody InviteMemberCommand request) {
        request.setStudioId(studioId);
        memberApplicationService.invite(request);
        return Result.success();
    }

    @PostMapping("/{id}/members/{companionId}/audit")
    public Result<Void> auditMember(@PathVariable("id") Long studioId,
                                    @PathVariable Long companionId,
                                    @RequestParam boolean approved) {
        memberApplicationService.auditMember(studioId, companionId, approved);
        return Result.success();
    }

    @PutMapping("/{id}/members/{companionId}/role")
    public Result<Void> changeRole(@PathVariable("id") Long studioId,
                                   @PathVariable Long companionId,
                                   @RequestBody ChangeRoleCommand request) {
        request.setStudioId(studioId);
        request.setCompanionId(companionId);
        memberApplicationService.changeRole(request);
        return Result.success();
    }

    @PutMapping("/{id}/leader")
    public Result<Void> changeLeader(@PathVariable("id") Long studioId,
                                     @RequestBody ChangeLeaderCommand request) {
        request.setStudioId(studioId);
        memberApplicationService.changeLeader(request);
        return Result.success();
    }

    @PutMapping("/{id}/members/sort")
    public Result<Void> sortMembers(@PathVariable("id") Long studioId,
                                    @RequestBody SortMembersCommand request) {
        request.setStudioId(studioId);
        memberApplicationService.sortMembers(request);
        return Result.success();
    }
}
