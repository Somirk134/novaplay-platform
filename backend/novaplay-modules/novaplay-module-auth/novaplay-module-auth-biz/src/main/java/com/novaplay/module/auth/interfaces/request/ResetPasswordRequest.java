package com.novaplay.module.auth.interfaces.request;

import com.novaplay.module.auth.domain.enums.ReceiverType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Forgot-password reset request, authorized by a RESET verify code.
 */
@Data
public class ResetPasswordRequest {

    @NotBlank(message = "接收方不能为空")
    private String receiver;

    @NotNull(message = "接收方类型不能为空")
    private ReceiverType receiverType;

    @NotBlank(message = "验证码不能为空")
    private String verifyCode;

    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
