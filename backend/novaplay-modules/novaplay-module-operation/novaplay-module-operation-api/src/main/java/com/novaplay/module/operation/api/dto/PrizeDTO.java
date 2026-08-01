package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;


@Data
public class PrizeDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String prizeCode;
    private String prizeName;
    private String prizeType;
    private String prizeValueJson;
    private Integer sortOrder;
    private String status;
    private Integer totalStock;
    private Integer remainStock;
}
