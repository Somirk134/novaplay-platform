package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ListUserCouponsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private String status;
    private Integer page;
    private Integer size;
    private String sort;
}
