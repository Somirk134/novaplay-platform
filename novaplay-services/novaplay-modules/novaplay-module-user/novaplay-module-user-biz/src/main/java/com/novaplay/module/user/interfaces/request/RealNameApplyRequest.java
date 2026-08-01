package com.novaplay.module.user.interfaces.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Real-name verification application (实名认证申请).
 */
@Data
public class RealNameApplyRequest {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "身份证号不能为空")
    private String idCardNo;
}
