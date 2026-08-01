package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class DiscountPreviewDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Boolean applicable;
    private Long discountAmount;
    private Long payAmount;
    private String reason;
}
