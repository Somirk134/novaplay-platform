package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TimeWindowDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
}
