package com.novaplay.module.auth.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.dto.CaptchaDTO;
import com.novaplay.module.auth.application.support.AuthCacheKeys;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Image captcha use cases: generation persists a code and one-shot verify
 * consumes it regardless of the outcome.
 */
@ExtendWith(MockitoExtension.class)
class CaptchaApplicationServiceTest {

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private CaptchaApplicationService service;

    @Test
    @DisplayName("generate returns an id + base64 image and stores the code with the captcha TTL")
    void generate() {
        CaptchaDTO dto = service.generate();
        assertThat(dto.getCaptchaId()).isNotBlank();
        assertThat(dto.getImageBase64()).isNotBlank();
        assertThat(dto.getExpireSeconds()).isEqualTo(AuthCacheKeys.CAPTCHA_TTL.toSeconds());
        verify(cacheService).set(eq(AuthCacheKeys.captcha(dto.getCaptchaId())), any(), any(Duration.class));
    }

    @Test
    @DisplayName("verify passes for a case-insensitive match and consumes the stored code")
    void verify_success() {
        String key = AuthCacheKeys.captcha("cid");
        when(cacheService.get(key, String.class)).thenReturn(Optional.of("aB3d"));

        assertDoesNotThrow(() -> service.verify("cid", "ab3D"));
        verify(cacheService).delete(key);
    }

    @Test
    @DisplayName("verify throws CAPTCHA_INVALID when the code is missing or wrong")
    void verify_failure() {
        String key = AuthCacheKeys.captcha("cid");
        when(cacheService.get(key, String.class)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class, () -> service.verify("cid", "abcd"));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.CAPTCHA_INVALID.getCode());
        verify(cacheService).delete(key);
    }

    @Test
    @DisplayName("verify rejects blank arguments up-front")
    void verify_blank() {
        BusinessException ex = assertThrows(BusinessException.class, () -> service.verify("", "abcd"));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.CAPTCHA_INVALID.getCode());
    }
}
