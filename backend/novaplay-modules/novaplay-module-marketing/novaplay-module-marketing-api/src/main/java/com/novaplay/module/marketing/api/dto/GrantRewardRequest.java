package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
public class GrantRewardRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private String rewardType;
    private String rewardSource;
    private String sourceId;
    private Map<String, Object> rewardPayload;
    private String idempotentKey;
}
