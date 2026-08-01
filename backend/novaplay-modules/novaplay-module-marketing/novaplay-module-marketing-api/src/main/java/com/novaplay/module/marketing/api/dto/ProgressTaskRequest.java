package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ProgressTaskRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long taskId;
    private Integer increment;
    private String bizType;
    private String bizId;
    private String idempotentKey;
}
