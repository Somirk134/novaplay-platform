package com.novaplay.module.auth.interfaces.controller;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.Result;
import com.novaplay.framework.security.core.LoginHelper;
import com.novaplay.framework.web.support.ServletUtils;
import com.novaplay.module.auth.application.command.ChangePasswordCommand;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.application.command.ResetPasswordCommand;
import com.novaplay.module.auth.application.dto.LoginResultDTO;
import com.novaplay.module.auth.application.dto.LoginStatusDTO;
import com.novaplay.module.auth.application.dto.OnlineSessionDTO;
import com.novaplay.module.auth.application.query.OnlineSessionQuery;
import com.novaplay.module.auth.application.service.AuthApplicationService;
import com.novaplay.module.auth.application.service.PasswordApplicationService;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.model.vo.DeviceInfo;
import com.novaplay.module.auth.interfaces.request.ChangePasswordRequest;
import com.novaplay.module.auth.interfaces.request.LoginRequest;
import com.novaplay.module.auth.interfaces.request.ResetPasswordRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Authentication endpoints: login / logout / renewal / status / online
 * sessions / kick-out / password change & reset.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthApplicationService authApplicationService;
    private final PasswordApplicationService passwordApplicationService;

    @PostMapping("/login")
    public Result<LoginResultDTO> login(@Valid @RequestBody LoginRequest request,
                                        HttpServletRequest httpRequest) {
        LoginCommand command = new LoginCommand(
                request.getLoginMethod(),
                request.getIdentifier(),
                request.getPassword(),
                request.getVerifyCode(),
                request.getProvider(),
                request.getAuthorizationCode(),
                request.getClientType(),
                new DeviceInfo(request.getDeviceId(), request.getDeviceName(), request.getDeviceType()),
                request.isRememberMe(),
                ServletUtils.getClientIp(httpRequest));
        return Result.success(authApplicationService.login(command));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authApplicationService.logout();
        return Result.success();
    }

    @PostMapping("/token/renew")
    public Result<Void> renew() {
        authApplicationService.renew();
        return Result.success();
    }

    @GetMapping("/status")
    public Result<LoginStatusDTO> status() {
        return Result.success(authApplicationService.loginStatus());
    }

    @GetMapping("/sessions")
    public Result<List<OnlineSessionDTO>> sessions() {
        return Result.success(authApplicationService.listOnlineSessions(
                new OnlineSessionQuery(currentAccountId())));
    }

    /**
     * Kick a single session (device) of the current account.
     */
    @DeleteMapping("/sessions/{tokenValue}")
    public Result<Void> kickToken(@PathVariable String tokenValue) {
        authApplicationService.kickoutToken(tokenValue);
        return Result.success();
    }

    /**
     * Force-logout every session of an account (admin operation).
     */
    @DeleteMapping("/accounts/{accountId}/sessions")
    public Result<Void> kickAccount(@PathVariable Long accountId) {
        authApplicationService.kickoutAccount(accountId);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        passwordApplicationService.changePassword(new ChangePasswordCommand(
                currentAccountId(), request.getOldPassword(), request.getNewPassword()));
        return Result.success();
    }

    @PostMapping("/password/reset")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordApplicationService.resetPassword(new ResetPasswordCommand(
                request.getReceiver(), request.getReceiverType(),
                request.getVerifyCode(), request.getNewPassword()));
        return Result.success();
    }

    private Long currentAccountId() {
        Long accountId = LoginHelper.getUserId();
        if (accountId == null) {
            throw new BusinessException(AuthErrorCode.TOKEN_INVALID);
        }
        return accountId;
    }
}
