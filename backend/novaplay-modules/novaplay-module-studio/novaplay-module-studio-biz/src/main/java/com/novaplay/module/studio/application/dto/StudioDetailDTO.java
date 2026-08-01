package com.novaplay.module.studio.application.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class StudioDetailDTO {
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
    private List<StudioMemberDetailDTO> members;
}
