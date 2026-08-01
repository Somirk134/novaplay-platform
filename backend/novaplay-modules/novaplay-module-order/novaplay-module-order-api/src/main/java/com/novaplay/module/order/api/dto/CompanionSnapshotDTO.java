package com.novaplay.module.order.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CompanionSnapshotDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long companionId;
    private Long userId;
    private String companionNo;
    private String nickname;
    private String avatarUrl;
    private Integer companionLevel;
}
