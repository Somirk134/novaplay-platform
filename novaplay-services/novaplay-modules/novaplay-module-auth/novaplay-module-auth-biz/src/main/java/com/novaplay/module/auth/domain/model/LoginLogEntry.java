package com.novaplay.module.auth.domain.model;

import com.novaplay.module.auth.domain.enums.LoginType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Append-only login audit record (auth_login_log).
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoginLogEntry {

    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String RESULT_FAILED = "FAILED";

    private Long accountId;
    private LoginType loginType;
    private String loginIp;
    private String loginLocation;
    private String deviceInfo;
    private String result;
    private String failReason;

    public static LoginLogEntry success(Long accountId, LoginType loginType,
                                        String loginIp, String deviceInfo) {
        return LoginLogEntry.builder()
                .accountId(accountId)
                .loginType(loginType)
                .loginIp(loginIp)
                .deviceInfo(deviceInfo)
                .result(RESULT_SUCCESS)
                .build();
    }

    public static LoginLogEntry failed(Long accountId, LoginType loginType,
                                       String loginIp, String deviceInfo, String failReason) {
        return LoginLogEntry.builder()
                .accountId(accountId)
                .loginType(loginType)
                .loginIp(loginIp)
                .deviceInfo(deviceInfo)
                .result(RESULT_FAILED)
                .failReason(failReason)
                .build();
    }
}
