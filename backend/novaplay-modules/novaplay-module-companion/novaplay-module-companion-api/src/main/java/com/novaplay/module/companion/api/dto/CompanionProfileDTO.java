package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class CompanionProfileDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long companionId;
    private Long userId;
    private String companionNo;
    private String status;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Integer companionLevel;
    private List<String> tagNames;
    private Double avgRating;
    private Integer orderCount;
}
