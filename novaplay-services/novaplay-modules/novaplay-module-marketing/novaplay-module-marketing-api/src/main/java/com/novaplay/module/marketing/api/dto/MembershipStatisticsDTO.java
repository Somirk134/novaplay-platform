package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class MembershipStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String levelCode;
    private Long activeCount;
    private Long newCount;
    private Long expiredCount;
    private Long cancelledCount;
}
