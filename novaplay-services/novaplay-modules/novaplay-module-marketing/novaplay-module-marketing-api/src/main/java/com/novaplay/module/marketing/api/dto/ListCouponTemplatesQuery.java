package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ListCouponTemplatesQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String status;
    private String couponType;
    private Integer page;
    private Integer size;
    private String sort;
}
