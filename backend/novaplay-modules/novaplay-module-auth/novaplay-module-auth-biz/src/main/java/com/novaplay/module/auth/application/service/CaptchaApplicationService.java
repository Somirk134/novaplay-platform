package com.novaplay.module.auth.application.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.dto.CaptchaDTO;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Image captcha use cases (002 表7-1: auth:captcha:{id}, TTL 5min).
 *
 * <p>Slider captcha is a reserved capability: the verify contract stays
 * the same (captchaId + user answer), only the generator differs.
 */
@Service
@RequiredArgsConstructor
public class CaptchaApplicationService {

    private static final int WIDTH = 130;
    private static final int HEIGHT = 48;
    private static final int CODE_LENGTH = 4;
    private static final int LINE_COUNT = 10;

    private final CacheService cacheService;

    public CaptchaDTO generate() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(WIDTH, HEIGHT, CODE_LENGTH, LINE_COUNT);
        String captchaId = IdUtil.fastSimpleUUID();
        cacheService.set(AuthCacheKeys.captcha(captchaId), captcha.getCode(), AuthCacheKeys.CAPTCHA_TTL);
        return CaptchaDTO.builder()
                .captchaId(captchaId)
                .imageBase64(captcha.getImageBase64Data())
                .expireSeconds(AuthCacheKeys.CAPTCHA_TTL.toSeconds())
                .build();
    }

    /**
     * One-shot verification: the stored code is consumed no matter the
     * comparison succeeds or fails (anti replay/brute-force).
     */
    public void verify(String captchaId, String captchaCode) {
        if (captchaId == null || captchaId.isBlank() || captchaCode == null || captchaCode.isBlank()) {
            throw new BusinessException(AuthErrorCode.CAPTCHA_INVALID);
        }
        String key = AuthCacheKeys.captcha(captchaId);
        Optional<String> stored = cacheService.get(key, String.class);
        cacheService.delete(key);
        if (stored.isEmpty() || !stored.get().equalsIgnoreCase(captchaCode)) {
            throw new BusinessException(AuthErrorCode.CAPTCHA_INVALID);
        }
    }
}
