package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class DateRangeDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private LocalDate startDate;
    private LocalDate endDate;
}
