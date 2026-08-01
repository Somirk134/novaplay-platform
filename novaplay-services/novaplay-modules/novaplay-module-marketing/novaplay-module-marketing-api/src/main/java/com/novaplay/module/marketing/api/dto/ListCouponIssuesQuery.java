package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ListCouponIssuesQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long templateId;
    private String status;
    private Integer page;
    private Integer size;
}
