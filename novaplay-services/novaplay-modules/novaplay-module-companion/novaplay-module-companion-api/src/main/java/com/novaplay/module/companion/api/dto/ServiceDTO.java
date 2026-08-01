package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ServiceDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long serviceId;
    private Long companionId;
    private Long gameId;
    private String serviceNo;
    private String serviceTitle;
    private String status;
    private List<ServicePriceDTO> prices;
}
