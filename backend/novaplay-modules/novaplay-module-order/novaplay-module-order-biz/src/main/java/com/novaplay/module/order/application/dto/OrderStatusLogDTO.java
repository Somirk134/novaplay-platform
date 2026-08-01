package com.novaplay.module.order.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderStatusLogDTO {

    private Long id;
    private String fromStatus;
    private String toStatus;
    private String operatorType;
    private Long operatorId;
    private String changeReason;
    private LocalDateTime createdAt;
}
