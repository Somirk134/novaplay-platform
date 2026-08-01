package com.novaplay.module.auth.application.support;

import com.novaplay.common.constant.CacheKeyConstants;
import com.novaplay.module.auth.domain.enums.VerifyCodeBizType;

import java.time.Duration;

/**
 * Identity domain cache key layout (002 表7-1).
 *
 * <pre>
 * novaplay:auth:captcha:{captchaId}          TTL 5min
 * novaplay:auth:verify:{biz}:{receiver}      TTL 5min
 * novaplay:auth:verify:limit:{receiver}      TTL 60s
 * novaplay:auth:login:fail:{identifier}      TTL 30min
 * novaplay:auth:login:lock:{identifier}      TTL 30min
 * </pre>
 */
public final class AuthCacheKeys {

    private AuthCacheKeys() {
    }

    public static final String CAPTCHA_PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "auth:captcha:";
    public static final String VERIFY_CODE_PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "auth:verify:";
    public static final String VERIFY_LIMIT_PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "auth:verify:limit:";
    public static final String LOGIN_FAIL_PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "auth:login:fail:";
    public static final String LOGIN_LOCK_PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "auth:login:lock:";

    public static final Duration CAPTCHA_TTL = Duration.ofMinutes(5);
    public static final Duration VERIFY_CODE_TTL = Duration.ofMinutes(5);
    public static final Duration VERIFY_SEND_INTERVAL = Duration.ofSeconds(60);

    public static String captcha(String captchaId) {
        return CAPTCHA_PREFIX + captchaId;
    }

    public static String verifyCode(VerifyCodeBizType bizType, String receiver) {
        return VERIFY_CODE_PREFIX + bizType.name().toLowerCase() + ":" + receiver;
    }

    public static String verifyLimit(String receiver) {
        return VERIFY_LIMIT_PREFIX + receiver;
    }

    public static String loginFail(String identifierKey) {
        return LOGIN_FAIL_PREFIX + identifierKey;
    }

    public static String loginLock(String identifierKey) {
        return LOGIN_LOCK_PREFIX + identifierKey;
    }
}
