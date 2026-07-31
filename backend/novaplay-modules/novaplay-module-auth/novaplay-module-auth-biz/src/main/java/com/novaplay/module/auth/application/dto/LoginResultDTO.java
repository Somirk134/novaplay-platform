package com.novaplay.module.auth.application.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Login use-case output.
 */
@Data
@Builder
public class LoginResultDTO {

    private Long accountId;
    private String tokenValue;
    /** Token validity in seconds, -1 = never expires. */
    private long expiresInSeconds;
}
