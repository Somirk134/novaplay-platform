package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class ListCheckInRecordsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private LocalDate checkinDateFrom;
    private LocalDate checkinDateTo;
    private Integer page;
    private Integer size;
}
