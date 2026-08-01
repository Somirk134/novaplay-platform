package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class ListOnlineCampaignsQuery implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Integer page;
    private Integer size;
}
