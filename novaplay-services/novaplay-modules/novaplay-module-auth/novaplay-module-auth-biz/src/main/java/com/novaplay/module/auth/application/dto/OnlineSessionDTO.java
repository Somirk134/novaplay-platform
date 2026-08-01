package com.novaplay.module.auth.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Online session listing item; the token value is masked to avoid
 * session hijacking through the listing endpoint.
 */
@Data
@Builder
public class OnlineSessionDTO {

    private String maskedToken;
    private String deviceId;
    private String clientType;
    private String loginIp;
    private LocalDateTime expireAt;
}
