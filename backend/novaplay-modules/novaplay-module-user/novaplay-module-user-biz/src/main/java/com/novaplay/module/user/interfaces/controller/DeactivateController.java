package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.command.DeactivateCommand;
import com.novaplay.module.user.application.dto.DeactivateApplyDTO;
import com.novaplay.module.user.application.service.DeactivateApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.interfaces.request.DeactivateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Account deactivation endpoints (注销申请/撤销/确认/进度查询).
 */
@RestController
@RequestMapping("/api/v1/users/me/deactivation")
@RequiredArgsConstructor
public class DeactivateController {

    private final DeactivateApplicationService deactivateApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping
    public Result<DeactivateApplyDTO> apply(@Valid @RequestBody DeactivateRequest request) {
        return Result.success(deactivateApplicationService.apply(
                currentUserResolver.requireUserId(),
                new DeactivateCommand(request.getReason())));
    }

    /**
     * Cancel the ongoing application during the cooling-off period.
     */
    @DeleteMapping
    public Result<Void> cancel() {
        deactivateApplicationService.cancel(currentUserResolver.requireUserId());
        return Result.success();
    }

    /**
     * Confirm after the cooling-off period; deactivates the user and
     * kicks all login sessions.
     */
    @PostMapping("/confirm")
    public Result<Void> confirm() {
        deactivateApplicationService.confirm(currentUserResolver.requireUserId());
        return Result.success();
    }

    /**
     * Ongoing application status; {@code null} when none exists.
     */
    @GetMapping
    public Result<DeactivateApplyDTO> getStatus() {
        return Result.success(
                deactivateApplicationService.getStatus(currentUserResolver.requireUserId()));
    }
}
