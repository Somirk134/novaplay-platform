package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CreateTaskRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String taskCode;
    private String taskName;
    private String taskType;
    private Integer targetValue;
    private String rewardType;
    private String rewardValue;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer dailyLimit;
}
