package com.novaplay.module.auth.interfaces.request;

import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Unified login request; field usage depends on {@link #loginMethod}.
 */
@Data
public class LoginRequest {

    @NotNull(message = "登录方式不能为空")
    private LoginMethod loginMethod;

    /** Phone / email / username depending on the login method. */
    private String identifier;

    /** Raw password for password methods. */
    private String password;

    /** SMS / email verify code for code methods. */
    private String verifyCode;

    /** Third-party provider for THIRD_PARTY. */
    private ThirdPartyProvider provider;

    /** Third-party authorization code. */
    private String authorizationCode;

    @NotNull(message = "客户端类型不能为空")
    private ClientType clientType;

    private String deviceId;
    private String deviceName;
    private String deviceType;

    private boolean rememberMe;
}
