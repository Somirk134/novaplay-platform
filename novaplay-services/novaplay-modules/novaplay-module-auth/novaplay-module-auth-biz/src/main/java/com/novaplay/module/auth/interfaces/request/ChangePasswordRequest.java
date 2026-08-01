package com.novaplay.module.auth.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Self-service password change request (logged-in account).
 */
@Data
public class ChangePasswordRequest {

    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
