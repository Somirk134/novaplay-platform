package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class PointRecordDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private String changeType;
    private Long points;
    private Long balanceAfter;
    private String bizType;
    private LocalDateTime createdAt;
}
