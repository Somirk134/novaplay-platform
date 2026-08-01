package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class GetUserGrowthQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private String ownerType;
}
