package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Deactivation apply view (注销申请).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeactivateApplyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long applyId;
    /** PENDING / COOLING / COMPLETED / CANCELLED */
    private String status;
    private String reason;
    private LocalDateTime coolingEndAt;
    private LocalDateTime completedAt;
}
