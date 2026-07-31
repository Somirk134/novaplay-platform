package com.novaplay.module.auth.application.command;

import com.novaplay.module.auth.domain.enums.ReceiverType;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;

/**
 * Verify code sending input; guarded by an image captcha and a per
 * receiver send-interval limit.
 */
public record SendVerifyCodeCommand(
        String receiver,
        ReceiverType receiverType,
        VerifyCodeBizType bizType,
        String captchaId,
        String captchaCode,
        String sendIp) {
}
