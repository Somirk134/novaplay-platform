package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ServicePriceDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long priceId;
    private String pricingType;
    private String pricingLabel;
    private Long unitPrice;
    private boolean defaultPrice;
}
