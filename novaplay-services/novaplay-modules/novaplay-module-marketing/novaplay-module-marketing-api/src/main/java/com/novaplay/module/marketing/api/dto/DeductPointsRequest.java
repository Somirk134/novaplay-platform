package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class DeductPointsRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long points;
    private String bizType;
    private String bizId;
    private String idempotentKey;
}
