package com.novaplay.module.auth.application.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Image captcha output: opaque id + base64 data URI.
 */
@Data
@Builder
public class CaptchaDTO {

    private String captchaId;
    /** data:image/png;base64,... */
    private String imageBase64;
    private long expireSeconds;
}
