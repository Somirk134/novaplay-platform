package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CreateCouponIssueRequest implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String issueCode;
    private Long templateId;
    private Long campaignId;
    private Integer totalCount;
    private Integer perUserLimit;
    private LocalDateTime issueStartAt;
    private LocalDateTime issueEndAt;
    private String channel;
}
