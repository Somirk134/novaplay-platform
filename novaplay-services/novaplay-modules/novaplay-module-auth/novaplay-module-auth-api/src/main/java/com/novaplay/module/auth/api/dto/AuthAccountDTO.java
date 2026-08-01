package com.novaplay.module.auth.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Published account snapshot exposed to other domains.
 *
 * <p>Sensitive identifiers (phone/email) are masked; other domains must
 * never receive raw credentials from the identity domain.
 */
@Data
public class AuthAccountDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long accountId;
    private String maskedPhone;
    private String maskedEmail;
    /** NORMAL / BANNED / DEACTIVATED */
    private String status;
    /** PHONE / EMAIL / WECHAT / QQ */
    private String registerSource;
    private LocalDateTime lastLoginAt;
}
