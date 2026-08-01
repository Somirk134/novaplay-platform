package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CouponIssueDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private String issueCode;
    private Long templateId;
    private Integer totalCount;
    private Integer remainingCount;
    private String status;
}
