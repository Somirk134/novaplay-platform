package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Account deactivation application (注销申请).
 */
@Data
public class DeactivateRequest {

    @Size(max = 200, message = "注销原因长度不能超过200个字符")
    private String reason;
}
