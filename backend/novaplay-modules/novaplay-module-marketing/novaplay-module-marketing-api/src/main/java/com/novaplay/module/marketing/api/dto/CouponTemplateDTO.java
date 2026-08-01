package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CouponTemplateDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private String templateCode;
    private String templateName;
    private String couponType;
    private String status;
}
