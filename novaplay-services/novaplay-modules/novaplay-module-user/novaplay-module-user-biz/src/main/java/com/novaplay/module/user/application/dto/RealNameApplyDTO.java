package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Real-name apply view; name and ID card are always masked - the raw
 * values never leave the domain.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealNameApplyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long applyId;
    /** PENDING / APPROVED / REJECTED */
    private String status;
    private String maskedRealName;
    private String maskedIdCardNo;
    private String rejectReason;
    private LocalDateTime approvedAt;
}
