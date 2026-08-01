package com.novaplay.module.studio.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class StudioMemberDetailDTO {
    private Long memberId;
    private Long companionId;
    private Long userId;
    private String role;
    private Integer shareRatio;
    private String status;
    private Integer sortOrder;
    private LocalDateTime joinedAt;
    private String nickname;
}
