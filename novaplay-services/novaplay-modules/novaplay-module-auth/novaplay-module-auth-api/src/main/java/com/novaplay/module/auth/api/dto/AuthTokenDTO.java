package com.novaplay.module.auth.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Published token descriptor for gateway / BFF token introspection.
 */
@Data
public class AuthTokenDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tokenValue;
    private Long accountId;
    /** Remaining validity in seconds, -1 = never expires. */
    private Long remainSeconds;
    private boolean active;
}
