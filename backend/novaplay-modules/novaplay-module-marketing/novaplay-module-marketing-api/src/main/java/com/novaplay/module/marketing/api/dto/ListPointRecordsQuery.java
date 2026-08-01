package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ListPointRecordsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private String changeType;
    private Integer page;
    private Integer size;
}
