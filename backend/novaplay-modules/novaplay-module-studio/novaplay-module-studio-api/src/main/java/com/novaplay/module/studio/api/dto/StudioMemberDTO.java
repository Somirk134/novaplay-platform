package com.novaplay.module.studio.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class StudioMemberDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long memberId;
    private Long studioId;
    private Long companionId;
    private Long userId;
    private String role;
    private Integer shareRatio;
    private String status;
    private Integer sortOrder;
    private LocalDateTime joinedAt;
}
