package com.novaplay.module.studio.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StudioDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long studioId;
    private Long ownerId;
    private String studioNo;
    private String studioName;
    private String logoUrl;
    private String coverUrl;
    private String intro;
    private String notice;
    private String status;
    private Integer level;
    private Integer memberCount;
    private Long totalIncome;
    private BigDecimal avgRating;
    private LocalDateTime createdAt;
}
