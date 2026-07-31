package com.novaplay.module.auth.application.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Current login status snapshot (token introspection).
 */
@Data
@Builder
public class LoginStatusDTO {

    private boolean loggedIn;
    private Long accountId;
    /** Remaining seconds, -1 = never expires, -2 = no token. */
    private long tokenRemainSeconds;
}
