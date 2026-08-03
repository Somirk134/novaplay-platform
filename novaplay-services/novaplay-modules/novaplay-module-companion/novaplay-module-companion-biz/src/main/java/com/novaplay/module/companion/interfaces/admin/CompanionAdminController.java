package com.novaplay.module.companion.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.companion.application.command.AuditCompanionCommand;
import com.novaplay.module.companion.application.command.BanCompanionCommand;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.application.service.CompanionAdminQueryApplicationService;
import com.novaplay.module.companion.application.service.CompanionServiceApplicationService;
import com.novaplay.module.companion.application.dto.CompanionApplyDetailDTO;
import com.novaplay.module.companion.application.dto.CompanionApplySearchResultDTO;
import com.novaplay.module.companion.interfaces.admin.request.AuditCompanionRequest;
import com.novaplay.module.companion.interfaces.admin.request.BanCompanionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/companions")
@RequiredArgsConstructor
public class CompanionAdminController {

    private final CompanionApplicationService applicationService;
    private final CompanionServiceApplicationService serviceApplicationService;
    private final CompanionAdminQueryApplicationService adminQueryApplicationService;

    @GetMapping("/applications")
    public Result<CompanionApplySearchResultDTO> applications(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String applyNo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(adminQueryApplicationService.search(status, userId, applyNo, page, size));
    }

    @GetMapping("/applications/{applyId}")
    public Result<CompanionApplyDetailDTO> applicationDetail(@PathVariable Long applyId) {
        return Result.success(adminQueryApplicationService.getDetail(applyId));
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody AuditCompanionRequest request) {
        AuditCompanionCommand cmd = new AuditCompanionCommand();
        cmd.setApplyId(request.getApplyId());
        cmd.setApproved(request.isApproved());
        cmd.setRejectReason(request.getRejectReason());
        cmd.setAuditorId(request.getAuditorId());
        applicationService.audit(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/ban")
    public Result<Void> ban(@PathVariable("id") Long companionId, @RequestBody BanCompanionRequest request) {
        BanCompanionCommand cmd = new BanCompanionCommand();
        cmd.setCompanionId(companionId);
        cmd.setReason(request.getReason());
        applicationService.ban(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable("id") Long companionId) {
        applicationService.restore(companionId);
        return Result.success();
    }

    @PostMapping("/{id}/services/{serviceId}/enable")
    public Result<Void> enableService(@PathVariable("id") Long companionId,
                                      @PathVariable Long serviceId) {
        serviceApplicationService.enableService(companionId, serviceId);
        return Result.success();
    }

    @PostMapping("/{id}/services/{serviceId}/disable")
    public Result<Void> disableService(@PathVariable("id") Long companionId,
                                       @PathVariable Long serviceId) {
        serviceApplicationService.disableService(companionId, serviceId);
        return Result.success();
    }
}
