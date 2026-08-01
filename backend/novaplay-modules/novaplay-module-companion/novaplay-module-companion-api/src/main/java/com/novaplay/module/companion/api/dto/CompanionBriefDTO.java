package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CompanionBriefDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long companionId;
    private String companionNo;
    private String nickname;
    private String avatarUrl;
    private String status;
    private Integer companionLevel;
    private Double avgRating;
    private Integer orderCount;
}
