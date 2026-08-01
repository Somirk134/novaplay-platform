package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TaskStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long taskId;
    private Long completedCount;
    private Long rewardedCount;
    private Long inProgressCount;
    private Long participationCount;
}
