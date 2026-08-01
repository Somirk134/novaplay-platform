package com.novaplay.module.studio.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.studio.application.command.AuditStudioCommand;
import com.novaplay.module.studio.application.command.BanStudioCommand;
import com.novaplay.module.studio.application.service.StudioApplicationService;
import com.novaplay.module.studio.application.service.StudioMemberApplicationService;
import com.novaplay.module.studio.interfaces.admin.request.AuditStudioRequest;
import com.novaplay.module.studio.interfaces.admin.request.BanStudioRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/studios")
@RequiredArgsConstructor
public class StudioAdminController {

    private final StudioApplicationService applicationService;
    private final StudioMemberApplicationService memberApplicationService;

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody AuditStudioRequest request) {
        AuditStudioCommand cmd = new AuditStudioCommand();
        cmd.setApplyId(request.getApplyId());
        cmd.setApproved(request.isApproved());
        cmd.setRejectReason(request.getRejectReason());
        cmd.setAuditorId(request.getAuditorId());
        applicationService.audit(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable("id") Long studioId) {
        applicationService.enable(studioId);
        return Result.success();
    }

    @PostMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable("id") Long studioId) {
        applicationService.disable(studioId);
        return Result.success();
    }

    @PostMapping("/{id}/ban")
    public Result<Void> ban(@PathVariable("id") Long studioId, @RequestBody BanStudioRequest request) {
        BanStudioCommand cmd = new BanStudioCommand();
        cmd.setStudioId(studioId);
        cmd.setReason(request.getReason());
        applicationService.ban(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable("id") Long studioId) {
        applicationService.restore(studioId);
        return Result.success();
    }

    @PostMapping("/{id}/dissolve")
    public Result<Void> dissolve(@PathVariable("id") Long studioId) {
        applicationService.dissolve(studioId);
        return Result.success();
    }

    @DeleteMapping("/{id}/members/{companionId}")
    public Result<Void> removeMember(@PathVariable("id") Long studioId,
                                     @PathVariable Long companionId) {
        memberApplicationService.remove(studioId, companionId);
        return Result.success();
    }
}
