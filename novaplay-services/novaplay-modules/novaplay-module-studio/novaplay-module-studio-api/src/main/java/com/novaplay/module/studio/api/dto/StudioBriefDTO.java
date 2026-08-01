package com.novaplay.module.studio.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class StudioBriefDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long studioId;
    private String studioNo;
    private String studioName;
    private String logoUrl;
    private String status;
    private Integer level;
    private Integer memberCount;
    private BigDecimal avgRating;
}
