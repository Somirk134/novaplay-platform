package com.novaplay.module.payment.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Idempotent record aggregate for payment callbacks and commands.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class IdempotentRecord {

    private Long id;
    private String idempotentKey;
    private String bizType;
    private String resultJson;
    private LocalDateTime expireAt;
}
