package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CheckInResponse implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Integer continuousDays;
    private Boolean rewarded;
    private String rewardType;
    private String rewardValue;
}
