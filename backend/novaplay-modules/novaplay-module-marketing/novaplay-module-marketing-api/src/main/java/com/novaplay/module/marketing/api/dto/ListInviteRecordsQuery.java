package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ListInviteRecordsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long inviterId;
    private String status;
    private Integer page;
    private Integer size;
    private String sort;
}
