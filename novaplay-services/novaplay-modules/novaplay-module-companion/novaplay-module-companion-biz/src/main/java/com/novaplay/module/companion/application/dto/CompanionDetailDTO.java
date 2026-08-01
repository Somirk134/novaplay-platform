package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CompanionDetailDTO {
    private Long companionId;
    private Long userId;
    private String companionNo;
    private String status;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Integer companionLevel;
    private LocalDateTime certifiedAt;
    private Double avgRating;
    private Integer orderCount;
    private List<String> tagNames;
}
