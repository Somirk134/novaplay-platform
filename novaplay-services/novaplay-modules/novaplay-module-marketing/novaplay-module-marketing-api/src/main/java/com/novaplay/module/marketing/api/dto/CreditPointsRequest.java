package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CreditPointsRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long points;
    private String bizType;
    private String bizId;
    private String idempotentKey;
    private LocalDateTime expireAt;
}
