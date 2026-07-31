package com.novaplay.module.auth.interfaces.request;

import com.novaplay.module.auth.domain.enums.ReceiverType;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Verify code sending request, guarded by an image captcha.
 */
@Data
public class SendVerifyCodeRequest {

    @NotBlank(message = "接收方不能为空")
    private String receiver;

    @NotNull(message = "接收方类型不能为空")
    private ReceiverType receiverType;

    @NotNull(message = "业务类型不能为空")
    private VerifyCodeBizType bizType;

    @NotBlank(message = "图片验证码ID不能为空")
    private String captchaId;

    @NotBlank(message = "图片验证码不能为空")
    private String captchaCode;
}
