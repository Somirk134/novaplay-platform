package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TaskProgressDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long taskId;
    private Integer progress;
    private Integer targetValue;
    private String status;
    private Boolean completed;
}
