package com.novaplay.module.auth.domain.enums;

import com.novaplay.common.enums.ErrorCode;

/**
 * Identity domain error codes (10 01 xx segment).
 */
public enum AuthErrorCode implements ErrorCode {

    ACCOUNT_NOT_FOUND(100101, "账号不存在"),
    CREDENTIAL_INVALID(100102, "账号或密码错误"),
    ACCOUNT_BANNED(100103, "账号已被封禁"),
    ACCOUNT_DEACTIVATED(100104, "账号已注销"),
    ACCOUNT_LOCKED(100105, "登录失败次数过多，账号已临时锁定"),
    CAPTCHA_INVALID(100106, "图片验证码错误或已过期"),
    VERIFY_CODE_INVALID(100107, "验证码错误或已过期"),
    VERIFY_CODE_TOO_FREQUENT(100108, "验证码发送过于频繁，请稍后再试"),
    PASSWORD_POLICY_VIOLATION(100109, "密码不满足复杂度要求"),
    OLD_PASSWORD_MISMATCH(100110, "原密码不正确"),
    LOGIN_METHOD_NOT_SUPPORTED(100111, "该登录方式暂未开放"),
    TOKEN_INVALID(100112, "登录状态已失效"),
    CREDENTIAL_EXPIRED(100113, "登录凭证已过期，请重置密码"),
    THIRD_PARTY_NOT_BOUND(100114, "第三方账号未绑定"),
    DEVICE_NOT_FOUND(100115, "设备不存在");

    private final int code;
    private final String message;

    AuthErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
