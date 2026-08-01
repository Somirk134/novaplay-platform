package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Growth / level progression view (成长信息).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrowthInfoDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer userLevel;
    private Integer growthValue;
    private Integer maxLevel;
    /** Growth still required for the next level, 0 at max level. */
    private Integer growthToNextLevel;
    /** Cumulative growth threshold of the next level, null at max level. */
    private Integer nextLevelThreshold;
}
