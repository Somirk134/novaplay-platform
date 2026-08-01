package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CompanionDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long companionId;
    private Long userId;
    private String companionNo;
    private String status;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private Integer companionLevel;
    private LocalDateTime certifiedAt;
}
