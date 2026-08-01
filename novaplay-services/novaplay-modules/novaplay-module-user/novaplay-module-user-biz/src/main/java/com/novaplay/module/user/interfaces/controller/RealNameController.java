package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.command.RealNameApplyCommand;
import com.novaplay.module.user.application.dto.RealNameApplyDTO;
import com.novaplay.module.user.application.service.RealNameApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.interfaces.request.RealNameApplyRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Real-name verification endpoints (实名认证申请/查询).
 *
 * <p>Auditing is an internal capability of the application layer only;
 * no back-office review endpoint is exposed in this phase.
 */
@RestController
@RequestMapping("/api/v1/users/me/real-name")
@RequiredArgsConstructor
public class RealNameController {

    private final RealNameApplicationService realNameApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping
    public Result<RealNameApplyDTO> apply(@Valid @RequestBody RealNameApplyRequest request) {
        return Result.success(realNameApplicationService.apply(
                currentUserResolver.requireUserId(),
                new RealNameApplyCommand(request.getRealName(), request.getIdCardNo())));
    }

    /**
     * Latest application of the current user; {@code null} when never
     * applied.
     */
    @GetMapping
    public Result<RealNameApplyDTO> getMyApply() {
        return Result.success(
                realNameApplicationService.getMyApply(currentUserResolver.requireUserId()));
    }
}
