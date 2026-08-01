package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
public class GrowthLevelDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String levelCode;
    private String levelName;
    private Integer minGrowthValue;
    private Integer maxGrowthValue;
    private String ownerType;
    private Map<String, Object> privilegesJson;
    private Integer sortOrder;
    private String status;
}
