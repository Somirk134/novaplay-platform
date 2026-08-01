package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class PointAccountDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long availablePoints;
    private Long frozenPoints;
    private String status;
}
