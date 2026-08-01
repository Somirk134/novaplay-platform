package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.DimensionCode;
import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class ReviewDimension {
    private Long id;
    private Long reviewId;
    private DimensionCode dimensionCode;
    private BigDecimal score;
}
