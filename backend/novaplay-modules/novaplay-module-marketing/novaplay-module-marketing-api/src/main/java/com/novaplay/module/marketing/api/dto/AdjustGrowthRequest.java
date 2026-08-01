package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class AdjustGrowthRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Integer delta;
    private String eventType;
    private String bizId;
    private String idempotentKey;
}
