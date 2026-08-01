package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class CheckInRecordDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private Long userId;
    private LocalDate checkinDate;
    private Integer continuousDays;
}
