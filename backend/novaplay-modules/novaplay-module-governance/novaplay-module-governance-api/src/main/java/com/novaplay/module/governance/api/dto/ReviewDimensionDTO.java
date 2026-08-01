package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ReviewDimensionDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String dimensionCode;
    private BigDecimal score;
}
