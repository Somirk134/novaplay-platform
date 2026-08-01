package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UserGrowthDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Integer growthValue;
    private String levelCode;
    private String levelName;
    private Integer growthToNextLevel;
    private String nextLevelCode;
}
