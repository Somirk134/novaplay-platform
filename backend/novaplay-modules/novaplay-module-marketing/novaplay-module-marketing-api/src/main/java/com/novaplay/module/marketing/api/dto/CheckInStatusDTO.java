package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class CheckInStatusDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Boolean checkedInToday;
    private Integer continuousDays;
    private LocalDate lastCheckInDate;
}
