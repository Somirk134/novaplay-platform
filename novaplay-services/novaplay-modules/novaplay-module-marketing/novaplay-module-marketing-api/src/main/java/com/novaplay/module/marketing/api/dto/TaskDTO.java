package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TaskDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private String taskCode;
    private String taskName;
    private String taskType;
    private Integer targetValue;
    private String rewardType;
    private String status;
}
