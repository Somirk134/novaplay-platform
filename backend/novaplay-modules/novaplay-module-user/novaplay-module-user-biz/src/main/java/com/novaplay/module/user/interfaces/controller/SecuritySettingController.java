package com.novaplay.module.user.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.user.application.command.ChangePayPasswordCommand;
import com.novaplay.module.user.application.command.ChangeWithdrawPasswordCommand;
import com.novaplay.module.user.application.command.SetPayPasswordCommand;
import com.novaplay.module.user.application.command.SetWithdrawPasswordCommand;
import com.novaplay.module.user.application.dto.SecuritySettingDTO;
import com.novaplay.module.user.application.query.SecuritySettingQuery;
import com.novaplay.module.user.application.service.SecuritySettingApplicationService;
import com.novaplay.module.user.application.support.CurrentUserResolver;
import com.novaplay.module.user.interfaces.request.ChangePayPasswordRequest;
import com.novaplay.module.user.interfaces.request.ChangeWithdrawPasswordRequest;
import com.novaplay.module.user.interfaces.request.SetPayPasswordRequest;
import com.novaplay.module.user.interfaces.request.SetWithdrawPasswordRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Security settings endpoints (支付密码 / 提现密码).
 */
@RestController
@RequestMapping("/api/v1/users/me/security")
@RequiredArgsConstructor
public class SecuritySettingController {

    private final SecuritySettingApplicationService securitySettingApplicationService;
    private final CurrentUserResolver currentUserResolver;

    @GetMapping
    public Result<SecuritySettingDTO> getSecuritySetting() {
        Long userId = currentUserResolver.requireUserId();
        return Result.success(securitySettingApplicationService.getSecuritySetting(
                new SecuritySettingQuery(userId)));
    }

    @PutMapping("/pay-password")
    public Result<SecuritySettingDTO> setPayPassword(@Valid @RequestBody SetPayPasswordRequest request) {
        Long userId = currentUserResolver.requireUserId();
        return Result.success(securitySettingApplicationService.setPayPassword(
                userId, new SetPayPasswordCommand(request.getPassword())));
    }

    @PutMapping("/pay-password/change")
    public Result<SecuritySettingDTO> changePayPassword(@Valid @RequestBody ChangePayPasswordRequest request) {
        Long userId = currentUserResolver.requireUserId();
        return Result.success(securitySettingApplicationService.changePayPassword(
                userId, new ChangePayPasswordCommand(request.getOldPassword(), request.getNewPassword())));
    }

    @PutMapping("/withdraw-password")
    public Result<SecuritySettingDTO> setWithdrawPassword(@Valid @RequestBody SetWithdrawPasswordRequest request) {
        Long userId = currentUserResolver.requireUserId();
        return Result.success(securitySettingApplicationService.setWithdrawPassword(
                userId, new SetWithdrawPasswordCommand(request.getPassword())));
    }

    @PutMapping("/withdraw-password/change")
    public Result<SecuritySettingDTO> changeWithdrawPassword(
            @Valid @RequestBody ChangeWithdrawPasswordRequest request) {
        Long userId = currentUserResolver.requireUserId();
        return Result.success(securitySettingApplicationService.changeWithdrawPassword(
                userId, new ChangeWithdrawPasswordCommand(request.getOldPassword(), request.getNewPassword())));
    }
}
