package com.novaplay.module.auth.interfaces.controller;

import com.novaplay.common.pojo.Result;
import com.novaplay.framework.web.support.ServletUtils;
import com.novaplay.module.auth.application.command.SendVerifyCodeCommand;
import com.novaplay.module.auth.application.dto.CaptchaDTO;
import com.novaplay.module.auth.application.service.CaptchaApplicationService;
import com.novaplay.module.auth.application.service.VerifyCodeApplicationService;
import com.novaplay.module.auth.interfaces.request.SendVerifyCodeRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Captcha and verify code endpoints (anonymous access).
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaApplicationService captchaApplicationService;
    private final VerifyCodeApplicationService verifyCodeApplicationService;

    /**
     * Issue an image captcha (base64 PNG + one-shot id).
     */
    @GetMapping("/captcha")
    public Result<CaptchaDTO> captcha() {
        return Result.success(captchaApplicationService.generate());
    }

    /**
     * Send an SMS / email verify code, guarded by the image captcha.
     */
    @PostMapping("/verify-code")
    public Result<Void> sendVerifyCode(@Valid @RequestBody SendVerifyCodeRequest request,
                                       HttpServletRequest httpRequest) {
        verifyCodeApplicationService.send(new SendVerifyCodeCommand(
                request.getReceiver(),
                request.getReceiverType(),
                request.getBizType(),
                request.getCaptchaId(),
                request.getCaptchaCode(),
                ServletUtils.getClientIp(httpRequest)));
        return Result.success();
    }
}
