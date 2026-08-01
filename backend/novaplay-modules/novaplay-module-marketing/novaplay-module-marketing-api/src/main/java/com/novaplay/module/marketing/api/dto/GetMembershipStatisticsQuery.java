package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class GetMembershipStatisticsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String levelCode;
    private LocalDate statDateFrom;
    private LocalDate statDateTo;
}
