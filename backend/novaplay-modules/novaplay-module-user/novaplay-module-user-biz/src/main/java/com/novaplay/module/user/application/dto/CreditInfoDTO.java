package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Credit standing view (信用信息).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditInfoDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer creditScore;
    private boolean frozen;
    private Integer freezeThreshold;
    private Integer maxScore;
}
