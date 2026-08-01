package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class GetMarketingOverviewQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private LocalDate statDateFrom;
    private LocalDate statDateTo;
}
